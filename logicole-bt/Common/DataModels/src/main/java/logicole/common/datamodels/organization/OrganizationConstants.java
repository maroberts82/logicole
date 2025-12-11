package logicole.common.datamodels.organization;

public class OrganizationConstants {
    public static final String SITE_ORG_TYPE_ID = "58efd83044c0a5e103d6f53f";  // Site Node Type Ref
    public static final String CUSTOMER_ORG_TYPE_ID = "58efd84244c0a5e103d6f553"; // Customer (SVC) Node Type Ref
    public static final String AGENCY_ORG_TYPE_ID = "58efd61944c0a5e103d6f362";
    public static final String SERVICE_ORG_TYPE_ID = "58efd64d44c0a5e103d6f397";

    public static final String ROOT_ORG_ID = "58d0581bdf121dce611b7170";
    public static final String DEV_ORG_ID = "5a0b41773eb8774c5d2328cc";

    public static final String ROOT_ORG_TYPE_ID = "58efd64244c0a5e103d6f38a";
    public static final String DEV_ORG_TYPE_ID = "59c92bfb67c093f90b2f1159";

    public static final String RP_FACILITY_ORG_TYPE_ID = "5c7ed75485677dc8b976f4b9";
    public static final String RP_INSTALLATION_SITE_ORG_TYPE_ID = "5c7ed74685677dc8b976f4b1";
    public static final String RP_INSTALLATION_ORG_TYPE_ID = "5c7ed72385677dc8b976f49f";
    public static final String RP_SERVICE_ORG_TYPE_ID = "5c7ed70985677dc8b976f493";

    public static final String LOGISTICS_ORG_TYPE_ID = "6050d92e32bd70e657f811fe";


    public static final String FM_ARMY = "fmArmy";
    public static final String FM_NAVY = "fmNavy";
    public static final String FM_AIR_FORCE = "fmAirForce";
    public static final String FM_MARINES = "fmMarineCorp";
    public static final String ARMY = "Army";
    public static final String NAVY = "Navy";
    public static final String AIR_FORCE = "AirForce";
    public static final String MARINES = "MarineCorp";



//    replacing this with the organization types represented by the NodeTreeStructure of the agency - called by roles
//    public static final List<ObjectId> ORG_TYPE_IDS =
//            List.of(new ObjectId(DEV_ORG_TYPE_ID),
//                    new ObjectId(ROOT_ORG_TYPE_ID),
//                    new ObjectId(AGENCY_ORG_TYPE_ID),
//                    new ObjectId(SERVICE_ORG_TYPE_ID),
//                    new ObjectId(REGION_ORG_TYPE_ID),
//                    new ObjectId(SITE_ORG_TYPE_ID),
//                    new ObjectId(CUSTOMER_ORG_TYPE_ID),
//                    new ObjectId(LOGISTICS_ORG_TYPE_ID));

    private OrganizationConstants() {}

    // TODO remove after applying this to the current user
    public static boolean isRootOrDevUser(String nodeId) {
		if (OrganizationConstants.DEV_ORG_ID.equals(nodeId) ||
			 OrganizationConstants.ROOT_ORG_ID.equals(nodeId) ) {
			return true;
		}

		return false;
	}

	// TODO remove
    public static boolean isRootOrDevTypeUser(String nodeTypeId) {
		if ( OrganizationConstants.ROOT_ORG_TYPE_ID.equals(nodeTypeId) ||
			 OrganizationConstants.DEV_ORG_TYPE_ID.equals(nodeTypeId) ) {
			return true;
		}
		
		return false;
	}
}
