package flight;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FlightSearchTest {

    private FlightSearch fs;
    private final ZoneId MEL = ZoneId.of("Australia/Melbourne");

    // today 2025-10-18
    @BeforeEach
    void setUp() {
        fs = new FlightSearch();
        fs.setClock(Clock.fixed(LocalDate.of(2025,10,18).atStartOfDay(MEL).toInstant(), MEL));
    }

    private void primeWithValidBaseline() {
        boolean ok = fs.runFlightSearch(
                "20/10/2025","mel", false,
                "25/10/2025","pvg", "economy",
                2, 1, 0
        );
        assertTrue(ok, "基线应为有效用例");
    }


    @Test
    void allValid_case1_economy_nonEmergency_adultsOnly() {
        boolean ok = fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","economy",
                1,0,0
        );
        assertTrue(ok);
        assertAll(
            ()->assertEquals("20/10/2025", fs.getDepartureDate()),
            ()->assertEquals("mel", fs.getDepartureAirportCode()),
            ()->assertFalse(fs.isEmergencyRowSeating()),
            ()->assertEquals("21/10/2025", fs.getReturnDate()),
            ()->assertEquals("syd", fs.getDestinationAirportCode()),
            ()->assertEquals("economy", fs.getSeatingClass()),
            ()->assertEquals(1, fs.getAdultPassengerCount()),
            ()->assertEquals(0, fs.getChildPassengerCount()),
            ()->assertEquals(0, fs.getInfantPassengerCount())
        );
    }

    @Test
    void allValid_case2_economy_emergency_noChildrenNoInfants() {
        boolean ok = fs.runFlightSearch(
                "20/10/2025","mel", true,
                "22/10/2025","lax","economy",
                2,0,0
        );
        assertTrue(ok);
        assertTrue(fs.isEmergencyRowSeating());
    }

    @Test
    void allValid_case3_premiumEconomy_nonEmergency_withInfant_ok() {
        // infet in premium economy；not allowed in business(3)
        boolean ok = fs.runFlightSearch(
                "20/10/2025","syd", false,
                "23/10/2025","cdg","premium economy",
                2,0,1
        );
        assertTrue(ok);
        assertEquals(1, fs.getInfantPassengerCount());
    }

    @Test
    void allValid_case4_firstClass_adultsOnly() {
        boolean ok = fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","doh","first",
                2,0,0
        );
        assertTrue(ok);
        assertEquals("first", fs.getSeatingClass());
    }

    // 1-9(1)
    @Test
    void cond1_totalPassengers_zero_invalid_and_stateNotChanged() {
        primeWithValidBaseline(); // 先设定基线
        boolean ok = fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","economy",
                0,0,0
        );
        assertFalse(ok);
        
        assertEquals("20/10/2025", fs.getDepartureDate());
    }

    @Test
    void cond1_totalPassengers_nine_valid_ten_invalid() {
        // 9 (valid)
        assertTrue(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "22/10/2025","pvg","economy",
                4,4,1
        ));
        // 10 (not valid)(not changed)
        String before = fs.getDepartureDate();
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "22/10/2025","pvg","economy",
                5,4,1
        ));
        assertEquals(before, fs.getDepartureDate());
    }

    // 2
    @Test
    void cond2_children_notAllowedInEmergency_orFirst() {
        primeWithValidBaseline();
        // emmergency + kid -> false
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", true,
                "21/10/2025","syd","economy",
                2,1,0
        ));
        // first + kid -> false
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","first",
                2,1,0
        ));
    }

    // 3
    @Test
    void cond3_infants_notAllowedInEmergency_orBusiness() {
        primeWithValidBaseline();
        // emmergency + infant -> false
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", true,
                "21/10/2025","syd","economy",
                2,0,1
        ));
        // business + infant -> false
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","business",
                2,0,1
        ));
    }

    //4
    @Test
    void cond4_children_atMostTwoPerAdult_boundary() {
        // = 2 * adult valid
        assertTrue(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","economy",
                2,4,0
        ));
        //over invalid
        String before = fs.getDepartureDate();
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","economy",
                2,5,0
        ));
        assertEquals(before, fs.getDepartureDate());
    }

    // 5
    @Test
    void cond5_infants_atMostAdults_boundary() {
        assertTrue(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","economy",
                3,0,3
        ));
        String before = fs.getDepartureDate();
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","economy",
                3,0,4
        ));
        assertEquals(before, fs.getDepartureDate());
    }

    // 6
    @Test
    void cond6_departure_today_ok_past_invalid() {
        // 2025-10-18 valid
        assertTrue(fs.runFlightSearch(
                "18/10/2025","mel", false,
                "20/10/2025","syd","economy",
                1,0,0
        ));
        // past invalid
        String before = fs.getDepartureDate();
        assertFalse(fs.runFlightSearch(
                "17/10/2025","mel", false,
                "20/10/2025","syd","economy",
                1,0,0
        ));
        assertEquals(before, fs.getDepartureDate());
    }

    //  7
    @Test
void cond7_strictDate_and_leapYear() {
    // 2028 ，feb 29 days；2027-10-20； 2028-02-29 ≥ 2027-10-20 valid
    assertTrue(fs.runFlightSearch(
            "20/10/2027","mel", false,
            "29/02/2028","syd","economy",
            1,0,0
    ));

    // wrong 31/04/2026
    String before = fs.getDepartureDate();
    assertFalse(fs.runFlightSearch(
            "31/04/2026","mel", false,
            "02/05/2026","syd","economy",
            1,0,0
    ));
    assertEquals(before, fs.getDepartureDate());

    //  2025-02-29 invalid
    assertFalse(fs.runFlightSearch(
            "28/02/2025","mel", false,
            "29/02/2025","syd","economy",
            1,0,0
    ));
}



    // 8
    @Test
    void cond8_return_before_depart_invalid_sameDay_ok() {
        // same day OK
        assertTrue(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "20/10/2025","syd","economy",
                1,0,0
        ));
        
        String before = fs.getDepartureDate();
        assertFalse(fs.runFlightSearch(
                "21/10/2025","mel", false,
                "20/10/2025","syd","economy",
                1,0,0
        ));
        assertEquals(before, fs.getDepartureDate());
    }

    // 9
    @Test
    void cond9_invalidClass() {
        primeWithValidBaseline();
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","ultra economy", // 非法舱位
                1,0,0
        ));
    }

    // 10 emergency only economy
    @Test
    void cond10_emergencyOnlyEconomy() {
        primeWithValidBaseline();
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", true,
                "21/10/2025","syd","business",
                1,0,0
        ));
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", true,
                "21/10/2025","syd","first",
                1,0,0
        ));
    }

    // 11
    @Test
    void cond11_airports_mustBeAllowed_and_notSame() {
        primeWithValidBaseline();
        
        assertFalse(fs.runFlightSearch(
                "20/10/2025","abc", false,
                "21/10/2025","syd","economy",
                1,0,0
        ));
        
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","mel","economy",
                1,0,0
        ));
    }

    
    @Test
    void extra_negativeChildrenOrInfants_areInvalid() {
        primeWithValidBaseline();
        assertFalse(fs.runFlightSearch(
                "20/10/2025","mel", false,
                "21/10/2025","syd","economy",
                11,-1,-1   
        ));
    }
}
