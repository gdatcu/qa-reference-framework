package eu.qualiadept.testaurant.support;

/** JUnit tags used to select tests (see the surefire configuration in pom.xml). */
public final class Tags {
    /** The test describes the intended behaviour and fails today because of an open bug. */
    public static final String KNOWN_ISSUE = "known-issue";
    /** The test changes data in the shared practice app (creates orders, lowers stock). */
    public static final String WRITES = "writes";

    private Tags() {
    }
}
