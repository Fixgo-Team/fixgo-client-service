package co.fixgo.client.dto;

/**
 * Maximum plaintext lengths. They follow the V1 columns; encrypted columns (AES-256-GCM, Base64)
 * grow by about 4/3 plus 28 bytes, so their plaintext limit is lower than the column size.
 * PHONE and ADDRESS are our choice (not in the SRS).
 */
public final class ClientLimits {

    public static final int FULL_NAME = 150;
    public static final int PHONE = 20;
    public static final int MUNICIPALITY = 100;
    public static final int NEIGHBORHOOD = 100;
    public static final int ADDRESS = 255;
    public static final int REFERENCE_POINT = 255;
    public static final int PLATE = 10;
    public static final int BRAND = 50;
    public static final int VEHICLE_TYPE = 50;

    private ClientLimits() {
    }
}
