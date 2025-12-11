package logicole.servers.maintenance.business.validator;

import logicole.common.datamodels.maintenance.technician.Technician;
import logicole.common.datamodels.maintenance.technician.TechnicianNode;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.maintenance.dao.TechnicianDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class TechnicianValidator extends BaseMaintenanceValidator {

    @Inject
    private TechnicianDao technicianDao;

    protected static final String TECHNICIAN_CANT_BE_NULL = "Technician cannot be null";
    protected static final String PKI_DN_INVALID = "PkiDn is null or invalid";
    protected static final String FULL_NAME_REQUIRED = "Full Name is required";
    protected static final String EMAIL_REQUIRED = "Email is required";
    protected static final String TECHNICIAN_ALREADY_EXISTS = "Technician already exists";
    protected static final String JOB_CLASS_REQUIRED = "Job Class is required";
    protected static final String EMPLOYEE_TYPE_REQUIRED = "Employee type is required";
    protected static final String AT_LEAST_ONE_USER_PROFILE_REQUIRED = "At least one technician user profile is required";
    protected static final String AT_LEAST_ONE_TECH_NODE_REQUIRED = "At least one technician node is required";
    protected static final String TECH_NODE_MUST_HAVE_VALID_ORG_NODE = "All technician nodes must have a valid org/node reference";
    protected static final String MUST_HAVE_ONE_PRIMARY_TECH_NODE = "Must specify one, and only one, primary technician node";
    protected static final String TECH_NODE_MUST_HAVE_NON_FUTURE_ARRIVAL_DATE = "All technician nodes must have a valid arrival date (not in the future)";
    protected static final String TECH_NODE_DATES_CANT_BE_OUT_OF_ORDER = "Departure date cannot be prior to arrival date, or in the future";
    protected static final String UPDATER_MUST_BE_PRIMARY_NODE = "Only a user from the technician's primary organization can update the technician record";
    protected static final String DEPARTURE_DATE_IS_REQUIRED_WHEN_INACTIVATING = "If inactivating technician, departure date is required";

    public void validateTechnicianCreate(Technician technician) {
        validateTechnician(technician, EActionType.CREATE);
    }

    public void validateTechnicianUpdate(Technician technician) {
        validateTechnician(technician, EActionType.UPDATE);
    }

    private void validateTechnician(Technician technician, EActionType actionType) {
        if (technician == null) {
            throw new ValidationException(TECHNICIAN_CANT_BE_NULL);
        }

        if (StringUtil.isBlankOrNull(StringUtil.parseNameFromPkiDn(technician.pkiDn))) {
            throw new ValidationException(PKI_DN_INVALID);
        }

        if (StringUtil.isBlankOrNull(technician.fullName)) {
            throw new ValidationException(FULL_NAME_REQUIRED);
        }

        if (StringUtil.isBlankOrNull(technician.email)) {
            throw new ValidationException(EMAIL_REQUIRED);
        }

        if (EActionType.CREATE.equals(actionType)) {
            checkIfTechnicianAlreadyExists(technician.pkiDn);
        }

        if (!isRefValid(technician.jobClassRef)) {
            throw new ValidationException(JOB_CLASS_REQUIRED);
        }

        if (technician.employeeType == null) {
            throw new ValidationException(EMPLOYEE_TYPE_REQUIRED);
        }

        if (ListUtil.isEmpty(technician.userProfileRefs)) {
            throw new ValidationException(AT_LEAST_ONE_USER_PROFILE_REQUIRED);
        }

        validateTechnicianNodes(technician);

        if (EActionType.UPDATE.equals(actionType)) {
            validateInactivationOfTechnician(technician);
        }
    }

    public void validateScopeForUpdateOrDelete(Technician persistedTechnician, String currentUserOrgId) {
        OrganizationRef technicianOrgRef = getPrimaryNode(persistedTechnician).nodeRef;
        if (!StringUtil.safeEquals(technicianOrgRef.getId(), currentUserOrgId)) {
            throw new ValidationException(UPDATER_MUST_BE_PRIMARY_NODE);
        }
    }

    private void checkIfTechnicianAlreadyExists(String pkiDn) {
        boolean isExistingTechnicianFound = technicianDao.isExistingTechnicianFound(pkiDn);
        if (isExistingTechnicianFound) {
            throw new ValidationException(TECHNICIAN_ALREADY_EXISTS);
        }
    }

    private void validateTechnicianNodes(Technician technician) {
        if (ListUtil.isEmpty(technician.technicianNodes)) {
            throw new ValidationException(AT_LEAST_ONE_TECH_NODE_REQUIRED);
        }

        for (TechnicianNode technicianNode : technician.technicianNodes) {
            if (!isRefValid(technicianNode.nodeRef)) {
                throw new ValidationException(TECH_NODE_MUST_HAVE_VALID_ORG_NODE);
            }

            validateTechnicianNodeDates(technicianNode);
        }

        getPrimaryNode(technician);
    }

    private void validateTechnicianNodeDates(TechnicianNode tn) {
        Date today = new Date();
        if (tn.arrivalDate == null || tn.arrivalDate.after(today)) {
            throw new ValidationException(TECH_NODE_MUST_HAVE_NON_FUTURE_ARRIVAL_DATE);
        }

        if (tn.departureDate != null &&
                (tn.departureDate.before(tn.arrivalDate) || tn.departureDate.after(today))) {
            throw new ValidationException(TECH_NODE_DATES_CANT_BE_OUT_OF_ORDER);
        }
    }

    private void validateInactivationOfTechnician(Technician technician) {
        TechnicianNode primaryNode = getPrimaryNode(technician);
        if (!primaryNode.isActive && primaryNode.departureDate == null) {
            throw new ValidationException(DEPARTURE_DATE_IS_REQUIRED_WHEN_INACTIVATING);
        }
    }

    private <T extends ReferenceObject> boolean isRefValid(T ref) {
        return (ref != null && !StringUtil.isBlankOrNull(ref.getId()));
    }

    public TechnicianNode getPrimaryNode(Technician technician) {
        List<TechnicianNode> primaryNodes = technician.technicianNodes.stream()
                .filter(node -> node.isPrimary)
                .collect(Collectors.toList());
        if (ListUtil.isEmpty(primaryNodes) || primaryNodes.size() > 1) {
            throw new ValidationException(MUST_HAVE_ONE_PRIMARY_TECH_NODE);
        }
        return primaryNodes.get(0);
    }

    private enum EActionType {
        CREATE,
        UPDATE,
        DELETE
    }

}
