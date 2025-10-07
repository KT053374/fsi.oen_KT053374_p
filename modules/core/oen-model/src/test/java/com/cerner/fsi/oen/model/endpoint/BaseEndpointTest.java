package com.cerner.fsi.oen.model.endpoint;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

/**
 * Abstract class for test BaseEndpintTest, extended by tests of Source and Destination Endpoint
 * @author DD019553
 *
 */
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "/spring/oen-model.xml")
public abstract class BaseEndpointTest {

	/**
	 * Test using register and unregister on a ComChannel
	 */
	@Test
	public abstract void testUnRegister() throws Exception;
	
	/**
	 * Test activate()
	 * 
	 * Within this test:
	 * 		1. Test the private method createDefaultProtocol by calling activate() with
	 * 		   a null protocol.
	 */
	@Test
	public abstract void testActivate() throws Exception;
	
	@Test
	public abstract void testInActivate() throws Exception;
	
	@Test
	public abstract void testSubscribe() throws Exception;

	@Test
	public abstract void testAddToTransaction() throws Exception;
	
	@Test
	public abstract void testPauseUntilInactive() throws Exception;
	
	@Test
	public abstract void testPauseUntilReady() throws Exception;
	
	@Test
	public abstract void testDispose() throws Exception;
	
}
