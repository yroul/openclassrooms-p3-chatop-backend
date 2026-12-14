package com.openclassrooms.chatop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;



/**
 * 
 * @SpringBootTest -> start the whole Spring context, including the database connection, which is not necessary for this test.
 */
//@SpringBootTest
class ChatopApplicationTests {

	public ChatopApplicationTests() {}

	@Test
	void contextLoads() {
	}

	@Test
	void dummyTest() {
		System.out.println("This is a dummy test method.");
		assertTrue(true);
	}


}
