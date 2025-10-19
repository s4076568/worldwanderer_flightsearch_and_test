package flight;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;


public class FlightSearch {
   private String  departureDate;
   private String  departureAirportCode;
   private boolean emergencyRowSeating;
   private String  returnDate;
   private String  destinationAirportCode; 
   private String  seatingClass;
   private int     adultPassengerCount;
   private int     childPassengerCount;
   private int     infantPassengerCount;

   public String  getDepartureDate()            { return departureDate; }
   public String  getDepartureAirportCode()     { return departureAirportCode; }
   public boolean isEmergencyRowSeating()       { return emergencyRowSeating; }
   public String  getReturnDate()               { return returnDate; }
   public String  getDestinationAirportCode()   { return destinationAirportCode; }
   public String  getSeatingClass()             { return seatingClass; }
   public int     getAdultPassengerCount()      { return adultPassengerCount; }
   public int     getChildPassengerCount()      { return childPassengerCount; }
   public int     getInfantPassengerCount()     { return infantPassengerCount; }

   private Clock clock = Clock.systemDefaultZone();               
   void setClock(Clock testClock) { this.clock = testClock; } 

   private static final Set<String> ALLOWED_CLASSES =             
      new HashSet<>(Arrays.asList("economy","premium economy","business","first"));
   private static final Set<String> ALLOWED_AIRPORTS =            
      new HashSet<>(Arrays.asList("syd","mel","lax","cdg","del","pvg","doh"));

    // DD/MM/YYYY 
   private static final DateTimeFormatter STRICT_DMY =            
      DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

  
      
    private LocalDate parseStrict(String dmy) {             
            try{
                return LocalDate.parse(dmy, STRICT_DMY);
            } catch (DateTimeParseException ex) {
            return null;
        }
    }                                                        

   public boolean runFlightSearch(String departureDate,    String departureAirportCode,   boolean emergencyRowSeating, 
                                  String returnDate,       String destinationAirportCode, String seatingClass, 
                                  int adultPassengerCount, int childPassengerCount,       int infantPassengerCount) {
      boolean valid = true;

      //TODO: Validate all the provided parameters.
      //if the search parameters meets the given conditions, 
      //   the function should initialise all the class attributes and return true.
      //else 
      //   the function should return false
   if (!ALLOWED_CLASSES.contains(seatingClass)) valid = false;

        // 11
        if (!ALLOWED_AIRPORTS.contains(departureAirportCode) || !ALLOWED_AIRPORTS.contains(destinationAirportCode)) valid = false;
        if (departureAirportCode != null && departureAirportCode.equals(destinationAirportCode)) valid = false;

        //7
        LocalDate dep = parseStrict(departureDate);
        LocalDate ret = parseStrict(returnDate);
        if (dep == null || ret == null) valid = false;

        // 6
        if (valid) {
            LocalDate today = LocalDate.now(clock);
            if (dep.isBefore(today)) valid = false;
        }

        // 8
        if (valid && ret.isBefore(dep)) valid = false;

        // 1
        long total = (long)adultPassengerCount + childPassengerCount + infantPassengerCount;
        if (total < 1 || total > 9) valid = false;

     
        
        if (adultPassengerCount < 0 || childPassengerCount < 0 || infantPassengerCount < 0) valid = false;

        // 10
        if (emergencyRowSeating && !"economy".equals(seatingClass)) valid = false;

        // 2
        if (childPassengerCount > 0) {
            if (emergencyRowSeating) valid = false;
            if ("first".equals(seatingClass)) valid = false;
        }

        // 3
        if (infantPassengerCount > 0) {
            if (emergencyRowSeating) valid = false;
            if ("business".equals(seatingClass)) valid = false;
        }

        // 4
        if (adultPassengerCount < 0 || childPassengerCount < 0) {
            valid = false;
        } else {
            if (childPassengerCount > 2L * adultPassengerCount) valid = false;
        }

        // 5
        if (infantPassengerCount > adultPassengerCount) valid = false;

        
        if (valid) {
           
            
            this.departureDate          = departureDate;
            this.departureAirportCode   = departureAirportCode;
            this.emergencyRowSeating    = emergencyRowSeating;
            this.returnDate             = returnDate;
            this.destinationAirportCode = destinationAirportCode;
            this.seatingClass           = seatingClass;
            this.adultPassengerCount    = adultPassengerCount;
            this.childPassengerCount    = childPassengerCount;
            this.infantPassengerCount   = infantPassengerCount;
        }
        return valid;
    }
}