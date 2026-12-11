package com.openclassrooms.chatop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.openclassrooms.chatop.service.HelloWorldService;

/**
 * 
 * @SpringBootTest -> start the whole Spring context, including the database connection, which is not necessary for this test.
 */
//@SpringBootTest
class ChatopApplicationTests {

	//@Autowired
	//if no @SpringBootTest, no Spring IoC
	private final HelloWorldService helloWorldService;

	public ChatopApplicationTests() {
		//Yep this us ugly and against all best practices, it's only for hello world purposes
		this.helloWorldService = new HelloWorldService();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void dummyTest() {
		System.out.println("This is a dummy test method.");
		assertTrue(true);
	}

	@Test
	void testHelloWorldSayHello() {
		String helloWorldMsg = helloWorldService.sayHello();
		assertEquals("Hello from HelloWorld class !",helloWorldMsg);
	}

}
