/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.hotel;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/**
 *
 * @author OMEGA
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({com.hotel.integration.IntegrationSuite.class, com.hotel.model.ModelSuite.class, com.hotel.config.ConfigSuite.class, com.hotel.listener.ListenerSuite.class, com.hotel.service.ServiceSuite.class, com.hotel.bean.BeanSuite.class, com.hotel.test.TestSuite.class, com.hotel.util.UtilSuite.class, com.hotel.dao.DaoSuite.class})
public class HotelSuite {

    @BeforeClass
    public static void setUpClass() throws Exception {
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }
    
}
