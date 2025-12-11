package logicole.common.datamodels.user;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RoleConstants {

    public static final String AUTHORIZED_ROLE_ID = "5807d6aaba8a76977f96f4b2";
    public static final String AUTHORIZED_ROLE_NAME = "Authorized";
    public static final String PRE_ACCESS_ROLE_ID = "59cebbdc43a078214445663b";
    public static final String PRE_ACCESS_ROLE_NAME = "Pre Access";
    public static final String ROLE_NOT_FOUND = "Role %s not found";

    // Legacy User Management
    public static final String USER_ADMIN_MANAGER_ROLE_ID = "59f78b7c4c105535f770bb4b";
    public static final String USER_MANAGER_ROLE_ID = "57800b36768bbb531eecd244";
    public static final String SLEP_ACCESS_MANAGER_ROLE_ROLE_ID = "5b50ff8b216603607e41a0e8";

    public static final List<String> USER_MANAGEMENT_ROLE_IDS = Stream.of(USER_ADMIN_MANAGER_ROLE_ID, USER_MANAGER_ROLE_ID, SLEP_ACCESS_MANAGER_ROLE_ROLE_ID)
            .collect(Collectors.toList());

    // User Request
    public static final String SUPERVISOR_ROLE_ID = "5d8e05aab80fa0470040628f";
    public static final String ACCESS_MANAGER_ROLE_ID = "5d8e0541b80fa0470040628e";
    public static final String ACCESS_REVIEWER_ROLE_ID = "5d9f37de5e5bba402bce6334";
    public static final String READ_ONLY_USER_REQUEST_MANAGEMENT_ROLE_ID = "5e5ead9a5ba9417fa8786cf3";
    public static final String LAMARR_ACCESS_MANAGER_ROLE_ID = "5d8e0541b80fa0470040628e";
    public static final String LAMARR_ACCESS_REVIEWER_ROLE_ID = "5d9f37de5e5bba402bce6334";
    public static final String LAMARR_SUPERVISOR_ROLE_ID = "5d8e05aab80fa0470040628f";

    public static final List<String> USER_REQUEST_ROLE_IDS = Stream.of(SUPERVISOR_ROLE_ID, ACCESS_MANAGER_ROLE_ID, ACCESS_REVIEWER_ROLE_ID, READ_ONLY_USER_REQUEST_MANAGEMENT_ROLE_ID)
            .collect(Collectors.toList());

    // Real Property
    public static final String SPACE_EQUIPMENT_CRITERIA_MANAGER_ID = "6019dd6c07d06f1cd7830018";
    public static final String FINAL_ACCEPTANCE_MANAGER_ID = "5ffcb1a7b08c6a13da02d64f";
    public static final String CMMS_MAXIMO_WORK_ORDER_MANAGER_ID = "600dd5348a5d8036e403b57a";
    public static final String QUALITY_ASSURANCE_MANAGER_ID = "5ffcc13cb08c6a13da02d658";
    public static final String QUALITY_CONTROL_MANAGER_ID = "5ffcc0d9b08c6a13da02d657";
    public static final String WORK_ORDER_REFERENCE_DATA_MANAGER_ID = "5f3c314c3bf537770ba8e11a";

}
