package quizassessment.util;

import quizassessment.model.AKCompetitor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;

/**
 * JUnit Test Class for CompetitorList
 * Tests the CompetitorList class methods.
 * Note: Some tests require database connection.
 * 
 * @author AK
 * @version 1.0
 */
public class CompetitorListTest {
    
    @Test
    public void testGetCompetitorReturnsNullForInvalidID() {
        // Test with non-existent ID
        AKCompetitor comp = CompetitorList.getCompetitor(99999);
        assertNull("Should return null for non-existent competitor", comp);
    }
    
    @Test
    public void testGetAllCompetitorsNotNull() {
        ArrayList<AKCompetitor> competitors = CompetitorList.getAllCompetitors();
        assertNotNull("Should not return null", competitors);
    }
    
    @Test
    public void testGetStatisticalSummaryTextNotEmpty() {
        String summary = CompetitorList.getStatisticalSummaryText();
        assertNotNull(summary);
        assertFalse(summary.isEmpty());
    }
    
    @Test
    public void testGetStatisticalSummaryContainsTotal() {
        String summary = CompetitorList.getStatisticalSummaryText();
        assertTrue(summary.contains("Total number of competitors"));
    }
    
    // ==================== Main method to run tests ====================
    
    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main("quizassessment.util.CompetitorListTest");
    }
}
