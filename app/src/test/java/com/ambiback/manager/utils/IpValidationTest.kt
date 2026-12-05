package com.ambiback.manager.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IpValidationTest {

    @Test
    fun acceptsValidIpv4() {
        assertTrue(IpValidation.isValidIp("192.168.1.1"))
        assertTrue(IpValidation.isValidIp("10.0.0.1"))
        assertTrue(IpValidation.isValidIp(" 127.0.0.1 "))
    }

    @Test
    fun rejectsInvalid() {
        assertFalse(IpValidation.isValidIp(""))
        assertFalse(IpValidation.isValidIp("not-an-ip"))
        assertFalse(IpValidation.isValidIp("192.168.1.256"))
        assertFalse(IpValidation.isValidIp("http://192.168.1.1"))
        assertFalse(IpValidation.isValidIp("::1"))
        assertFalse(IpValidation.isValidIp("2001:db8::1"))
        assertFalse(IpValidation.isValidIp("192.168.1.1:8080"))
    }

    @Test
    fun addressMayCarryPort() {
        assertTrue(IpValidation.isValidAddress("192.168.1.1"))
        assertTrue(IpValidation.isValidAddress(" 192.168.1.1:8080 "))
        assertFalse(IpValidation.isValidAddress("192.168.1.1:"))
        assertFalse(IpValidation.isValidAddress("192.168.1.1:0"))
        assertFalse(IpValidation.isValidAddress("192.168.1.1:65536"))
        assertFalse(IpValidation.isValidAddress("192.168.1.1:80/x"))
        assertFalse(IpValidation.isValidAddress("192.168.1.1:8080:1"))
        assertFalse(IpValidation.isValidAddress("host:8080"))
        assertFalse(IpValidation.isValidAddress("2001:db8::1"))
    }

    @Test
    fun portIsLeftOutWhenDefault() {
        assertEquals("192.168.1.1", IpValidation.withPort("192.168.1.1", 0))
        assertEquals("192.168.1.1", IpValidation.withPort("192.168.1.1", 80))
        assertEquals("192.168.1.1:8080", IpValidation.withPort("192.168.1.1", 8080))
        assertEquals("192.168.1.1", IpValidation.withPort("192.168.1.1", 70000))
        assertEquals(80, IpValidation.portOf("192.168.1.1"))
        assertEquals(8081, IpValidation.portOf("192.168.1.1:8081"))
    }
}
