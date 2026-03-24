# Design Document: Hotel Room Booking System

## Overview

The Hotel Room Booking System is a Java JSF web application using PrimeFaces components, designed to run in NetBeans 8.2 with JDK 1.8. The system provides a comprehensive booking platform where guests can search for available rooms, make reservations, and administrators can manage bookings. The application ensures three-way data synchronization between the web interface, NetBeans Database Services, and MySQL server running on WAMP.

The architecture follows the Model-View-Controller (MVC) pattern with JSF managed beans handling business logic, XHTML pages with PrimeFaces components for the presentation layer, and MySQL database for persistence. The system emphasizes complex availability checking through optimized SQL queries and maintains session state for booking transactions.

## Architecture

### Technology Stack
- **Frontend**: JSF 2.2 with PrimeFaces 6.x components, XHTML pages
- **Backend**: Java 8, JSF Managed Beans with session and request scopes
- **Database**: MySQL 5.7+ via WAMP server with JDBC connectivity
- **IDE**: NetBeans 8.2 with integrated Database Services
- **Server**: GlassFish Server 4.1.1 (bundled with NetBeans)
- **Build Tool**: Java Web Application (standard NetBeans project structure)

### System Architecture Layers

```mermaid
graph TB
    A[XHTML Pages with PrimeFaces] --> B[JSF Managed Beans]
    B --> C[Service Layer]
    C --> D[DAO Layer]
    D --> E[MySQL Database]
    
    F[NetBeans Database Services] --> E
    G[WAMP MySQL Server] --> E
    
    subgraph "Presentation Layer"
        A
    end
    
    subgraph "Business Logic Layer"
        B
        C
    end
    
    subgraph "Data Access Layer"
        D
    end
    
    subgraph "Data Layer"
        E
    end
```

### Component Interaction Flow

```mermaid
sequenceDiagram
    participant U as User
    participant X as XHTML Page
    participant MB as Managed Bean
    participant S as Service
    participant DAO as DAO
    participant DB as MySQL Database
    
    U->>X: Enter search criteria
    X->>MB: Submit form data
    MB->>S: Process search request
    S->>DAO: Query available rooms
    DAO->>DB: Execute availability SQL
    DB-->>DAO: Return results
    DAO-->>S: Room list
    S-->>MB: Available rooms
    MB-->>X: Update UI model
    X-->>U: Display results
```

## Components and Interfaces

### 1. Presentation Layer Components

#### XHTML Pages
- **index.xhtml**: Main search page with date selection and room type filters
- **search-results.xhtml**: Display available rooms with booking options
- **booking-form.xhtml**: Guest information capture and reservation confirmation
- **admin-dashboard.xhtml**: Administrative interface for booking management
- **booking-confirmation.xhtml**: Confirmation page with booking details

#### PrimeFaces Components Used
- **p:calendar**: Date picker for check-in/check-out dates with validation
- **p:dataTable**: Display search results and admin booking lists with filtering
- **p:selectOneMenu**: Room type selection dropdown
- **p:inputText**: Guest information input fields
- **p:commandButton**: Form submission and navigation buttons
- **p:messages**: Validation and error message display
- **p:dialog**: Modal dialogs for confirmations and details

### 2. Business Logic Layer Components

#### Managed Beans

**SearchBean (RequestScoped)**
```java
@ManagedBean(name = "searchBean")
@RequestScoped
public class SearchBean implements Serializable {
    private Date checkInDate;
    private Date checkOutDate;
    private String roomType;
    private List<Room> availableRooms;
    private int numberOfNights;
    
    // Methods: searchAvailableRooms(), calculateNights(), validateDates()
}
```

**BookingBean (SessionScoped)**
```java
@ManagedBean(name = "bookingBean")
@SessionScoped
public class BookingBean implements Serializable {
    private Room selectedRoom;
    private Guest guestDetails;
    private Date checkInDate;
    private Date checkOutDate;
    private BigDecimal totalPrice;
    private String bookingReference;
    
    // Methods: selectRoom(), submitBooking(), calculateTotal(), generateReference()
}
```

**AdminBean (SessionScoped)**
```java
@ManagedBean(name = "adminBean")
@SessionScoped
public class AdminBean implements Serializable {
    private List<Booking> allBookings;
    private Date filterStartDate;
    private Date filterEndDate;
    private String filterRoomNumber;
    
    // Methods: loadBookings(), filterBookings(), exportBookings()
}
```

### 3. Service Layer Components

**RoomService**
- `findAvailableRooms(Date checkIn, Date checkOut, String roomType)`: Complex availability checking
- `getRoomById(Long roomId)`: Retrieve specific room details
- `getAllRoomTypes()`: Get available room categories

**BookingService**
- `createBooking(Booking booking)`: Process new reservations with validation
- `findBookingsByDateRange(Date start, Date end)`: Admin booking queries
- `cancelBooking(String bookingReference)`: Handle cancellations
- `verifyAvailability(Room room, Date checkIn, Date checkOut)`: Final availability check

**GuestService**
- `saveGuest(Guest guest)`: Store guest information
- `findGuestByEmail(String email)`: Retrieve existing guest data

### 4. Data Access Layer Components

**RoomDAO**
```java
public interface RoomDAO {
    List<Room> findAvailableRooms(Date checkIn, Date checkOut, String roomType);
    Room findById(Long id);
    List<String> getAllRoomTypes();
}
```

**BookingDAO**
```java
public interface BookingDAO {
    void save(Booking booking);
    List<Booking> findByDateRange(Date start, Date end);
    List<Booking> findByRoomNumber(String roomNumber);
    Booking findByReference(String reference);
}
```

**GuestDAO**
```java
public interface GuestDAO {
    void save(Guest guest);
    Guest findByEmail(String email);
    Guest findById(Long id);
}
```

## Data Models

### Database Schema

```sql
-- Rooms table
CREATE TABLE rooms (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    room_number VARCHAR(10) UNIQUE NOT NULL,
    room_type VARCHAR(50) NOT NULL,
    capacity INT NOT NULL,
    price_per_night DECIMAL(10,2) NOT NULL,
    description TEXT,
    amenities TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Guests table
CREATE TABLE guests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bookings table (core availability checking table)
CREATE TABLE bookings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_reference VARCHAR(20) UNIQUE NOT NULL,
    room_id BIGINT NOT NULL,
    guest_id BIGINT NOT NULL,
    check_in_date DATE NOT NULL,
    check_out_date DATE NOT NULL,
    number_of_nights INT NOT NULL,
    total_price DECIMAL(10,2) NOT NULL,
    booking_status ENUM('CONFIRMED', 'CANCELLED', 'COMPLETED') DEFAULT 'CONFIRMED',
    booking_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    FOREIGN KEY (guest_id) REFERENCES guests(id),
    INDEX idx_room_dates (room_id, check_in_date, check_out_date),
    INDEX idx_booking_reference (booking_reference)
);
```

### Java Entity Classes

**Room Entity**
```java
public class Room implements Serializable {
    private Long id;
    private String roomNumber;
    private String roomType;
    private int capacity;
    private BigDecimal pricePerNight;
    private String description;
    private String amenities;
    private boolean isActive;
    private Date createdAt;
    
    // Constructors, getters, setters, equals, hashCode
}
```

**Guest Entity**
```java
public class Guest implements Serializable {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private Date createdAt;
    
    // Constructors, getters, setters, equals, hashCode
}
```

**Booking Entity**
```java
public class Booking implements Serializable {
    private Long id;
    private String bookingReference;
    private Room room;
    private Guest guest;
    private Date checkInDate;
    private Date checkOutDate;
    private int numberOfNights;
    private BigDecimal totalPrice;
    private BookingStatus status;
    private Date bookingDate;
    
    // Constructors, getters, setters, equals, hashCode
}
```

### Critical Availability Query

The core availability checking logic uses this optimized SQL query:

```sql
SELECT r.* FROM rooms r 
WHERE r.room_type = ? 
AND r.is_active = TRUE
AND r.id NOT IN (
    SELECT DISTINCT b.room_id 
    FROM bookings b 
    WHERE b.booking_status = 'CONFIRMED'
    AND NOT (b.check_out_date <= ? OR b.check_in_date >= ?)
)
ORDER BY r.price_per_night ASC;
```

This query finds rooms that are NOT booked during the requested date range by checking for overlapping bookings.

## Database Configuration

**Existing MySQL Setup**: Database already created on localhost:3306

### NetBeans Database Services Setup
1. **MySQL Driver Configuration**: Use MySQL Connector/J 5.1.49 (compatible with JDK 1.8)
2. **Connection URL**: `jdbc:mysql://localhost:3306/hotel_booking`
3. **NetBeans Services Connection**: Configure same connection parameters in Services > Databases
4. **MySQL Server**: Already running on localhost:3306 (existing setup)

### JDBC Configuration
```java
public class DatabaseConfig {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/hotel_booking";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = ""; // Update with your MySQL password if needed
    private static final String DRIVER_CLASS = "com.mysql.jdbc.Driver";
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
```

### NetBeans Project Structure and Dependencies

**Project Type**: Java Web Application (not Maven-based)
**Library Management**: NetBeans Libraries folder with JAR files

**Required JAR Dependencies**:
- **JSF Libraries**: jsf-api.jar, jsf-impl.jar (included with GlassFish)
- **PrimeFaces**: primefaces-6.2.jar (download and add to Libraries)
- **MySQL Connector**: mysql-connector-java-5.1.49.jar (add to Libraries)
- **GlassFish Libraries**: Automatically included when deploying to GlassFish 4.1.1

**web.xml Configuration for GlassFish**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app version="3.1" xmlns="http://java.sun.com/xml/ns/javaee" 
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" 
         xsi:schemaLocation="http://java.sun.com/xml/ns/javaee 
         http://java.sun.com/xml/ns/javaee/web-app_3_1.xsd">
    
    <display-name>Hotel Room Booking System</display-name>
    
    <!-- JSF Configuration -->
    <servlet>
        <servlet-name>Faces Servlet</servlet-name>
        <servlet-class>javax.faces.webapp.FacesServlet</servlet-class>
        <load-on-startup>1</load-on-startup>
    </servlet>
    <servlet-mapping>
        <servlet-name>Faces Servlet</servlet-name>
        <url-pattern>/faces/*</url-pattern>
    </servlet-mapping>
    <servlet-mapping>
        <servlet-name>Faces Servlet</servlet-name>
        <url-pattern>*.xhtml</url-pattern>
    </servlet-mapping>
    
    <!-- Welcome Files -->
    <welcome-file-list>
        <welcome-file>index.xhtml</welcome-file>
    </welcome-file-list>
    
    <!-- Context Parameters -->
    <context-param>
        <param-name>javax.faces.PROJECT_STAGE</param-name>
        <param-value>Development</param-value>
    </context-param>
    <context-param>
        <param-name>primefaces.THEME</param-name>
        <param-value>ui-lightness</param-value>
    </context-param>
</web-app>
```
## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

The following properties define the correctness requirements for the Hotel Room Booking System. Each property represents a universal rule that must hold across all valid inputs and system states.

### Property 1: Date Validation and Calculation
*For any* date selection input, the system should accept only future check-in dates, ensure check-out dates are after check-in dates, reject invalid combinations with appropriate error messages, and correctly calculate the number of nights as the difference between check-out and check-in dates.
**Validates: Requirements 1.1, 1.2, 1.3, 1.4**

### Property 2: Room Availability Accuracy
*For any* search request with valid date range and optional room type filter, the availability engine should return only rooms that are completely unbooked for the entire requested period, and when room type is specified, results should contain only rooms of that type.
**Validates: Requirements 2.1, 2.2, 2.5**

### Property 3: Search Result Completeness
*For any* availability search that returns rooms, each room result should include room type, price per night, total cost for the stay, and all other required room details.
**Validates: Requirements 2.4**

### Property 4: Booking Session Management
*For any* room selection and booking process, the system should maintain session state with selected room and date details throughout the booking process until confirmation or session timeout.
**Validates: Requirements 3.1, 6.2**

### Property 5: Guest Information Validation
*For any* guest information submitted in the booking form, the system should validate all required fields and reject incomplete or invalid guest data with appropriate error messages.
**Validates: Requirements 3.2**

### Property 6: Double-Booking Prevention
*For any* booking submission, the system should perform a final availability check immediately before confirmation and prevent multiple bookings for the same room during overlapping date ranges.
**Validates: Requirements 3.3, 4.2**

### Property 7: Booking Data Persistence
*For any* confirmed booking, the system should create a complete booking record with guest details, room assignment, date range, calculated total price, unique booking reference, and proper timestamps.
**Validates: Requirements 3.4, 3.5, 4.1, 4.5**

### Property 8: Price Calculation Consistency
*For any* room and date range combination, the total price calculation should equal the room's nightly rate multiplied by the number of nights in the stay.
**Validates: Requirements 4.3**

### Property 9: Booking Status Management
*For any* booking in the system, the booking status should be maintained correctly through state transitions (confirmed → cancelled/completed) with proper validation of status changes.
**Validates: Requirements 4.4**

### Property 10: Administrative Filtering
*For any* administrative booking query with date range or room number filters, the system should return only bookings that match the specified criteria and include all required booking and guest information.
**Validates: Requirements 5.2, 5.3, 5.5**

### Property 11: Administrative Modification Validation
*For any* administrative booking modification request, the system should validate the changes against business rules and allow only authorized modifications while maintaining data integrity.
**Validates: Requirements 5.4**

### Property 12: Input Security Validation
*For any* user input throughout the system, the input should be properly validated and sanitized to prevent SQL injection and other security vulnerabilities.
**Validates: Requirements 6.4**

### Property 13: Database Query Correctness
*For any* availability query execution, the system should use optimized SQL queries that correctly identify available rooms by checking for non-overlapping booking periods.
**Validates: Requirements 7.1**

### Property 14: Three-Way Data Synchronization
*For any* data modification (insert, update, delete) performed through the web application, NetBeans Database Services, or direct MySQL access, the changes should be immediately visible and consistent across all three access points.
**Validates: Requirements 7.2, 7.3, 7.4, 9.1, 9.2, 9.3**

### Property 15: Referential Integrity Maintenance
*For any* database operation involving rooms, bookings, and guests, the system should maintain referential integrity constraints and prevent orphaned records across all data access methods.
**Validates: Requirements 7.5**

## Error Handling

### Validation Error Handling
- **Date Validation Errors**: Clear messages for invalid date ranges, past dates, or malformed date inputs
- **Availability Errors**: Informative messages when no rooms are available with alternative date suggestions
- **Booking Errors**: Detailed error messages for incomplete guest information or booking conflicts
- **Session Errors**: Graceful handling of session timeouts with user notification and data cleanup

### Database Error Handling
- **Connection Failures**: Retry logic with exponential backoff for temporary database connectivity issues
- **Transaction Failures**: Proper rollback mechanisms to maintain data consistency
- **Constraint Violations**: User-friendly error messages for database constraint violations
- **Concurrent Access**: Optimistic locking to handle simultaneous booking attempts

### System Error Handling
- **Unexpected Exceptions**: Comprehensive logging with user-friendly error pages
- **Resource Exhaustion**: Graceful degradation when system resources are limited
- **External Service Failures**: Fallback mechanisms for external dependencies

## Testing Strategy

### Dual Testing Approach
The system will employ both unit testing and property-based testing to ensure comprehensive coverage:

**Unit Tests**: Verify specific examples, edge cases, and error conditions including:
- Specific date validation scenarios (leap years, month boundaries)
- Known booking conflict scenarios
- Database connection edge cases
- Session timeout handling
- Administrative permission checks

**Property Tests**: Verify universal properties across all inputs including:
- Date calculation correctness across all valid date ranges
- Availability checking accuracy with randomized booking data
- Price calculation consistency for all room types and stay durations
- Data synchronization across all three access points
- Security validation against various malicious input patterns

### Property-Based Testing Configuration
- **Testing Framework**: Use QuickCheck for Java or similar property-based testing library
- **Test Iterations**: Minimum 100 iterations per property test to ensure comprehensive input coverage
- **Test Data Generation**: Smart generators that create realistic hotel booking scenarios
- **Property Test Tags**: Each property test must reference its design document property using the format: **Feature: hotel-room-booking, Property {number}: {property_text}**

### Integration Testing
- **Database Integration**: Test three-way synchronization between web app, NetBeans Database Services, and MySQL
- **JSF Component Integration**: Verify PrimeFaces components work correctly with managed beans
- **Session Management Integration**: Test session state persistence across multiple requests
- **Security Integration**: Validate security measures work correctly in the full application context

### Performance Testing
- **Availability Query Performance**: Ensure complex availability queries perform adequately under load
- **Concurrent Booking Testing**: Verify system handles multiple simultaneous booking attempts
- **Database Connection Pool Testing**: Validate connection pooling works correctly under stress
- **Memory Usage Testing**: Ensure session management doesn't cause memory leaks

The testing strategy ensures that both specific scenarios and general system properties are thoroughly validated, providing confidence in the system's correctness and reliability.