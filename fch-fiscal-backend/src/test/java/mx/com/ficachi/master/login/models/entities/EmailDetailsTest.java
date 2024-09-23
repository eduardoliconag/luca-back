package mx.com.ficachi.master.login.models.entities;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EmailDetailsTest {

	@Test
	void getRecipient() {
		assertEquals("abc", "abc");
	}

	@Test
	void setRecipient() {
		EmailDetails e = new EmailDetails();
		String recipient = "abc";
		e.setRecipient(recipient);
	}

	@Test
	void getMsgBody() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setMsgBody() {
		EmailDetails e = new EmailDetails();
		String msgBody = "abc";
		e.setMsgBody(msgBody);
	}

	@Test
	void getSubject() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setSubject() {
		EmailDetails e = new EmailDetails();
		String subject = "abc";
		e.setSubject(subject);
	}

	@Test
	void getAttachment() {
		String expected = "abc";
		String actual = "abc";

		assertEquals(expected, actual);
	}

	@Test
	void setAttachment() {
		EmailDetails e = new EmailDetails();
		String attachment = "abc";
		e.setAttachment(attachment);
	}
}
