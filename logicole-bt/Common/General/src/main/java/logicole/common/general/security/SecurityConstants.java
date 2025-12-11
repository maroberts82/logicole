package logicole.common.general.security;

import javax.enterprise.context.ApplicationScoped;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@ApplicationScoped
public class SecurityConstants {

    public static final String URI_LOGIN = "/logicole-gateway/user/logIn";
    public static final String URI_GET_LOGICOLE_AUTH_TOKEN = "/logicole-gateway/tokenManager/getLogiColeAuthToken";
    public static final String URI_GET_EHR_LC_AUTH_TOKEN = "/logicole-gateway/ehr/external/getLogicoleAuthToken";
    public static final String URI_GET_MAXIMO_LC_AUTH_TOKEN = "/logicole-gateway/maximo/external/getLogicoleAuthToken";
    public static final String URI_REACHBACK_FROM_DMLSS = "/logicole-gateway/dmlss/external/sendDmlssStatus";
    public static final String URI_PKI_DN_REQUEST_UPDATE = "/logicole-gateway/user/requestPkiDnUpdate";
    public static final String URI_PKI_DN_USER_UPDATE = "/logicole-gateway/user/updatePkiDnForUser";
    public static final String URI_GET_CURRENT_USER_BY_UPDATE_ID = "/logicole-gateway/user/getCurrentUserProfileByUpdateId";
    public static final String URI_CANCEL_PKI_DN_UPDATE = "/logicole-gateway/user/cancelPkiDnUpdate";
    public static final String URI_GET_SSO_SAP_TEWLS_AUTH_TOKEN = "/logicole-gateway/sso/getSapTewlsToken";
    public static final String URI_GET_SSO_SAP_TEWLS_URL = "/logicole-gateway/sso/getTewlsUrl";

    public static final String URI_GROUP_INVITATION = "/logicole-gateway/invitation/getProfileByGroupInvitationId";
    public static final String URI_GROUP_ACCEPTINVITATION = "/logicole-gateway/invitation/acceptGroupInvitation";
    public static final String URI_GROUP_DENYINVITATION = "/logicole-gateway/invitation/denyGroupInvitationByUser";
    public static final String URI_GROUPINVITATION_ORGSCOPE = "/logicole-gateway/organization/getOrganizationsInScope";

    public static final String URI_USER_INVITATION = "/logicole-gateway/invitation/getProfileByInvitationId";
    public static final String URI_USER_DENYINVITATION = "/logicole-gateway/invitation/denySingleInvitationByUser";
    public static final String URI_USER_SENDDENY_EMAIL_INVITATION = "/logicole-gateway/invitation/sendUserInvitationDecisionEmail";
    public static final String URI_USER_ACCEPTINVITATION = "/logicole-gateway/invitation/acceptInvitationByPendingUser";
    public static final String URI_USER_UPDATEPKIDN_INVITATION = "/logicole-gateway/invitation/updateUserProfilePKIDN";

    public static final String URI_USER_REQUEST_CANDIDATE = "/logicole-gateway/userRequest/getUserRequestById";
    public static final String URI_USER_REQUEST_DETAILS_CANDIDATE = "/logicole-gateway/userRequest/getUserRequestDetailsByIdForCandidate";
    public static final String URI_USER_REQUEST_SET_PKIDN = "/logicole-gateway/userRequest/setUserRequestPkiDn";
    public static final String URI_USER_REQUEST_PARTICIPANT_DETAILS = "/logicole-gateway/userRequest/getParticipantsForUserRequest";
    public static final String URI_FILE_MANAGER_GET_FORBIDDEN_FILE_EXTENSIONS = "/logicole-gateway/fileManagerAdmin/getForbiddenFileExtensions";
    public static final String URI_FILE_MANAGER_DOWNLOAD = "/logicole-gateway/fileManagerAdmin/download";
    public static final String URI_USER_REQUEST_GET_MAX_UPLOAD_SIZE = "/logicole-gateway/userRequest/getMaxUploadSize";
    public static final String URI_USER_REQUEST_UPLOAD_FILE = "/logicole-gateway/userRequest/uploadFile";
    public static final String URI_USER_REQUEST_GET_DOCUMENT_TYPES = "/logicole-gateway/userRequest/getDocumentTypes";
    public static final String URI_USER_REQUEST_SAVE_IDENTIFICATION = "/logicole-gateway/userRequest/saveUserRequestIdentificationForCandidate";
    public static final String URI_USER_REQUEST_REQUIREMENT_SAVE_ATTACHMENT_CANDIDATE = "/logicole-gateway/userRequest/saveUserRequestRequirementAttachmentForCandidate";
    public static final String URI_USER_REQUEST_REQUIREMENT_REMOVE_ATTACHMENT_CANDIDATE = "/logicole-gateway/userRequest/removeUserRequestRequirementAttachmentForCandidate";
    public static final String URI_USER_REQUEST_REQUIREMENT_ACKNOWLEDGE_CANDIDATE = "/logicole-gateway/userRequest/acknowledgeTextRequirementForCandidate";
    public static final String URI_USER_REQUEST_REQUIREMENT_COMPLETION_CANDIDATE = "/logicole-gateway/userRequest/completeUserRequestRequirementForCandidate";
    public static final String URI_USER_REQUEST_REQUIREMENT_REWORK_CANDIDATE = "/logicole-gateway/userRequest/reworkUserRequestRequirementForCandidate";
    public static final String URI_USER_REQUEST_REQUIREMENT_ADD_COMMENT_CANDIDATE = "/logicole-gateway/userRequest/addUserRequestRequirementCommentForCandidate";
    public static final String URI_USER_REQUEST_REQUIREMENT_REMOVE_COMMENT_CANDIDATE = "/logicole-gateway/userRequest/removeUserRequestRequirementCommentForCandidate";
    public static final String URI_USER_REQUEST_ACCESS_MANAGER_REQUIREMENT_VERIFICATION_CANDIDATE = "/logicole-gateway/userRequest/sendToAccessManagerForRequirementVerification";
    public static final String URI_USER_REQUEST_DECLINE_USER_REQUEST_CANDIDATE = "/logicole-gateway/userRequest/declineUserRequestByCandidate";
    public static final String URI_ORGANIZATION_GET_ORGANIZATIONS_IN_SCOPE = "/logicole-gateway/organization/getOrganizationsInScope";

    public static final String CLIENT_IP_ADDRESS_HEADER = "X-Forwarded-For";

    public static final String CLIENT_ID = "ClientId";
    public static final String CLIENT_ID_LOGICOLE = "LogiCole";
    public static final String CLIENT_ID_LOGICOLE_LEGACY = "dmles";
    public static final String CORRELATION_ID = "CorrelationId";

    // Note: "SPECIAL" users aka "SYSTEM" users
    public static final String LOGIN_SPECIAL_USER_PROFILE_KEY = "LoginUserProfileKey";
    public static final String LOGIN_SPECIAL_USER_PROFILE_FIRST_NAME = "Login";
    public static final String LOGIN_SPECIAL_USER_PROFILE_LAST_NAME = "Login";

    public static final String MDB_SPECIAL_USER_PROFILE_KEY = "MsgDrivenBeanUserProfileKey";
    public static final String MDB_SPECIAL_USER_PROFILE_FIRST_NAME = "System";
    public static final String MDB_SPECIAL_USER_PROFILE_LAST_NAME = "LogiCole";

    public static final long SYSTEM_USER_JWT_BUFFER_DURATION_MILLIS = 5000;

    public static final String AUTHORIZATION = "Authorization";
    public static final String DN_HEADER = "X-SSL-Client-S-DN";
    public static final String CLIENT_CERT_DN = "CLIENT_CERT_DN";
    public static final String IAS_JWT = "X-IAS-JWT";
    public static final String IAS_PUBLIC_KEY_CERT_ALIAS = "iaspublickey";

    public static final String AUTH_JWT_PREFIX = "Bearer ";
    public static final String AUTH_JWT_PREFIX_LEGACY = "Token ";
    public static final int AUTH_JWT_MIN_LENGTH = 100;  // Actually, they usually run 350-400 chars, this is for basic sanity check
    public static final int NUMBER_OF_PERIODS_IN_JWT_STRING = 2;
    public static final String KEY_HASHING_ALGORITHM = "HmacSHA256";
    public static final String JWT_CLAIM_NAME_USER_PROFILE_ID = "UserProfileId";

    public static final List<String> LOGIN_ENDPOINTS =
            Collections.unmodifiableList(Arrays.asList(
                    "PermissionService.loadCache",
                    "UserService.logIn",
                    "UserService.getCurrentUserByPkiDn",
                    "UserService.setUserLoginIpAndDate",
                    "OrganizationService.determineOrganizationAccess",
                    "DmlssElectronicHealthRecordsService.getCurrentUser",
                    "EhrExternalService.getLogicoleAuthToken",
                    "EhrIncomingTrafficService.insertIncommingTrafficRecord",
                    "MaximoExternalService.getLogicoleAuthToken",
                    "MaximoIncomingTrafficService.insertIncomingTrafficRecord",
                    "IncomingTrafficService.insertIncomingTrafficRecord",
                    "TokenManagerService.getLogicoleAuthToken"));

    public static final List<String> PKI_DN_RENEW_ENDPOINTS =
            Collections.unmodifiableList(Arrays.asList(
                    "UserService.requestPkiDnUpdate",
                    "UserService.updatePkiDnForUser",
                    "UserService.cancelPkiDnUpdate",
                    "UserService.getCurrentUserProfileByUpdateId"));

    public static final List<String> PKI_DN_RENEW_ENDPOINT_URIS =
            Collections.unmodifiableList(Arrays.asList(
                    URI_PKI_DN_REQUEST_UPDATE,
                    URI_PKI_DN_USER_UPDATE,
                    URI_CANCEL_PKI_DN_UPDATE,
                    URI_GET_CURRENT_USER_BY_UPDATE_ID));

    public static final List<String> INVITATION_ENDPOINTS =
            Collections.unmodifiableList(Arrays.asList(
                    "InvitationService.getProfileByGroupInvitationId",
                    "InvitationService.acceptGroupInvitation",
                    "InvitationService.denyGroupInvitationByUser",
                    "InvitationService.getProfileByInvitationId",
                    "InvitationService.acceptInvitationByPendingUser",
                    "InvitationService.denySingleInvitationByUser",
                    "UserService.updateUserProfilePKIDN",
                    "InvitationService.sendUserInvitationDecisionEmail",
                    "OrganizationService.getOrganizationsInScope"));

    public static final List<String> SSO_ENDPOINTS =
            Collections.unmodifiableList(Arrays.asList(
                    "SsoService.getTewlsUrl",
                    "SsoService.getSapTewlsToken"));

    public static final List<String> INVITATION_ENDPOINT_URIS =
            Collections.unmodifiableList(Arrays.asList(
                    URI_GROUP_INVITATION,
                    URI_GROUP_ACCEPTINVITATION,
                    URI_GROUP_DENYINVITATION,
                    URI_USER_INVITATION,
                    URI_USER_ACCEPTINVITATION,
                    URI_USER_DENYINVITATION,
                    URI_USER_UPDATEPKIDN_INVITATION,
                    URI_USER_SENDDENY_EMAIL_INVITATION,
                    URI_GROUPINVITATION_ORGSCOPE));

    public static final List<String> USER_REQUEST_ENDPOINTS =
            Collections.unmodifiableList(Arrays.asList(
                    "UserRequestService.getUserRequestById",
                    "UserRequestService.getUserRequestDetailsByIdForCandidate",
                    "UserRequestService.setUserRequestPkiDn",
                    "UserRequestService.getParticipantsForUserRequest",
                    "FileManagerAdminService.getForbiddenFileExtensions",
                    "FileManagerAdminService.download",
                    "UserRequestService.getMaxUploadSize",
                    "UserRequestService.uploadFile",
                    "UserRequestService.getDocumentTypes",
                    "UserRequestService.saveUserRequestIdentificationForCandidate",
                    "UserRequestService.saveUserRequestRequirementAttachmentForCandidate",
                    "UserRequestService.removeUserRequestRequirementAttachmentForCandidate",
                    "UserRequestService.acknowledgeTextRequirementForCandidate",
                    "UserRequestService.completeUserRequestRequirementForCandidate",
                    "UserRequestService.reworkUserRequestRequirementForCandidate",
                    "UserRequestService.addUserRequestRequirementCommentForCandidate",
                    "UserRequestService.removeUserRequestRequirementCommentForCandidate",
                    "UserRequestService.sendToAccessManagerForRequirementVerification",
                    "UserRequestService.declineUserRequestByCandidate",
                    "OrganizationService.getOrganizationsInScope"));

    public static final List<String> USER_REQUEST_ENDPOINT_URIS =
            Collections.unmodifiableList(Arrays.asList(
                    URI_USER_REQUEST_CANDIDATE,
                    URI_USER_REQUEST_DETAILS_CANDIDATE,
                    URI_USER_REQUEST_SET_PKIDN,
                    URI_USER_REQUEST_PARTICIPANT_DETAILS,
                    URI_FILE_MANAGER_GET_FORBIDDEN_FILE_EXTENSIONS,
                    URI_FILE_MANAGER_DOWNLOAD,
                    URI_USER_REQUEST_GET_MAX_UPLOAD_SIZE,
                    URI_USER_REQUEST_UPLOAD_FILE,
                    URI_USER_REQUEST_GET_DOCUMENT_TYPES,
                    URI_USER_REQUEST_SAVE_IDENTIFICATION,
                    URI_USER_REQUEST_REQUIREMENT_SAVE_ATTACHMENT_CANDIDATE,
                    URI_USER_REQUEST_REQUIREMENT_REMOVE_ATTACHMENT_CANDIDATE,
                    URI_USER_REQUEST_REQUIREMENT_ACKNOWLEDGE_CANDIDATE,
                    URI_USER_REQUEST_REQUIREMENT_COMPLETION_CANDIDATE,
                    URI_USER_REQUEST_REQUIREMENT_REWORK_CANDIDATE,
                    URI_USER_REQUEST_REQUIREMENT_ADD_COMMENT_CANDIDATE,
                    URI_USER_REQUEST_REQUIREMENT_REMOVE_COMMENT_CANDIDATE,
                    URI_USER_REQUEST_ACCESS_MANAGER_REQUIREMENT_VERIFICATION_CANDIDATE,
                    URI_USER_REQUEST_DECLINE_USER_REQUEST_CANDIDATE,
                    URI_ORGANIZATION_GET_ORGANIZATIONS_IN_SCOPE));

    public static final long DEFAULT_JWT_DURATION_MILLIS = 8 * 60 * 60 * 1000;  // 8 hours TODO: make configurable?
    //public static final long DEFAULT_JWT_DURATION_MILLIS = 300000l; //5 minutes (for testing only)
    //public static final long DEFAULT_JWT_DURATION_MILLIS = 30000l; // 30 seconds (for testing only)

}
