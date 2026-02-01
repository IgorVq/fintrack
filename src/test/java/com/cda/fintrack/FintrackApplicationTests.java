package com.cda.fintrack;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.cda.fintrack.mappers.UserMapper;

@SpringBootTest
class FintrackApplicationTests {

	@MockBean
	private UserMapper userMapper;

	@Test
	void contextLoads() {
	}

}
