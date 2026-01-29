package bakery_inentory;

/**
 * Enum representing different units of measure commonly used in bakery operations.
 * Each unit has a display name and abbreviation for consistent usage throughout the application.
 */
public enum UnitOfMeasure {
    // Weight units
    POUNDS("Pounds", "lbs"),
    OUNCES("Ounces", "oz"),
    GRAMS("Grams", "g"),
    KILOGRAMS("Kilograms", "kg"),
    
    // Volume units
    CUPS("Cups", "cups"),
    TABLESPOONS("Tablespoons", "tbsp"),
    TEASPOONS("Teaspoons", "tsp"),
    FLUID_OUNCES("Fluid Ounces", "fl oz"),
    PINTS("Pints", "pt"),
    QUARTS("Quarts", "qt"),
    GALLONS("Gallons", "gal"),
    LITERS("Liters", "L"),
    MILLILITERS("Milliliters", "mL"),
    
    // Count units
    PIECES("Pieces", "pcs"),
    DOZEN("Dozen", "doz"),
    EACH("Each", "ea"),
    
    // Package units
    BAGS("Bags", "bags"),
    BOXES("Boxes", "boxes"),
    CONTAINERS("Containers", "containers"),
    PACKAGES("Packages", "pkg"),
    
    // Generic
    UNITS("Units", "units");
    
    private final String displayName;
    private final String abbreviation;
    
    UnitOfMeasure(String displayName, String abbreviation) {
        this.displayName = displayName;
        this.abbreviation = abbreviation;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getAbbreviation() {
        return abbreviation;
    }
    
    @Override
    public String toString() {
        return displayName + " (" + abbreviation + ")";
    }
    
    /**
     * Get UnitOfMeasure from display name or abbreviation
     */
    public static UnitOfMeasure fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return UNITS; // Default fallback
        }
        
        text = text.trim();
        for (UnitOfMeasure unit : UnitOfMeasure.values()) {
            if (unit.displayName.equalsIgnoreCase(text) || 
                unit.abbreviation.equalsIgnoreCase(text) ||
                unit.name().equalsIgnoreCase(text)) {
                return unit;
            }
        }
        return UNITS; // Default fallback if no match found
    }
    
    /**
     * Get all weight-related units
     */
    public static UnitOfMeasure[] getWeightUnits() {
        return new UnitOfMeasure[]{POUNDS, OUNCES, GRAMS, KILOGRAMS};
    }
    
    /**
     * Get all volume-related units
     */
    public static UnitOfMeasure[] getVolumeUnits() {
        return new UnitOfMeasure[]{CUPS, TABLESPOONS, TEASPOONS, FLUID_OUNCES, 
                                   PINTS, QUARTS, GALLONS, LITERS, MILLILITERS};
    }
    
    /**
     * Get all count-related units
     */
    public static UnitOfMeasure[] getCountUnits() {
        return new UnitOfMeasure[]{PIECES, DOZEN, EACH, UNITS};
    }
    
    /**
     * Get all package-related units
     */
    public static UnitOfMeasure[] getPackageUnits() {
        return new UnitOfMeasure[]{BAGS, BOXES, CONTAINERS, PACKAGES};
    }
} 