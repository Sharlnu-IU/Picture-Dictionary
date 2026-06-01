package com.picdict.vocabservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class VocabServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}

// Associates translations with Vocab Items and Labels depending on what Language user selects initially
// The vocab item is associated with translations which contain the translated word and connect to the audio
 
// So each label should have one vocab item which has multiple translations, and depending on what language is selected, the app shows the appropriate one
 
