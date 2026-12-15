package edu.course.lab07;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordPipelineTest {
    @Test
    void uppercasesAndSortsNonEmptyWordsWithoutChangingInput() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> original = new ArrayList<>(words);

        List<String> result = new WordPipeline().uppercaseAndSort(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(original, words);
    }
}
