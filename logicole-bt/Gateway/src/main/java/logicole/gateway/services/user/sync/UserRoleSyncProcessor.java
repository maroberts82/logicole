package logicole.gateway.services.user.sync;

import logicole.common.crossservice.sync.ISyncProcessor;
import logicole.common.crossservice.sync.SyncUtil;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.UserRequestService;
import logicole.gateway.services.user.UserService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class UserRoleSyncProcessor implements ISyncProcessor {

    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private UserService userService;
    @Inject
    private UserRequestService userRequestService;
    @Inject
    private ILogger logger;
    @Inject
    private SyncUtil syncUtil;

    @Override
    public void process(DataReferenceUpdate dataReferenceUpdate) {

        try {
            RoleRef roleRef = jsonUtil.deserialize(dataReferenceUpdate.getObject(), RoleRef.class);
            userRequestService.updateRoleRefs(roleRef);
            userService.updateAssignableRoleRefs(roleRef);

            List<UserProfile> users = userService.getUsersForRoleId(roleRef.id);
            syncUtil.logQueryResults(
                    users.size(), "UserProfile", EReferences.ROLE.toString(), roleRef.id);

            for (UserProfile user : users) {

                if (dataReferenceUpdate.getEntityDeleted()) {
                    logger.info(
                            "Found entityDeleted = true for Role id {}, stopping processing here.",
                            roleRef.id);
                    //TODO Actually handle the 'delete' scenario, or ensure it is not actually possible
                } else {
                    updateUserRoleRefs(user, roleRef);
                    logger.info("Updating User {} from Role {}", user.getId(), roleRef.id);
                }
            }
        } catch (IOException e) {
            logger.error("An error occurred while processing the updated Role: " + e.getMessage());
        }
    }

    void updateUserRoleRefs(UserProfile user, RoleRef roleRef) {

        List<RoleRef> roleRefs = user.roleRefs;
        if (syncUtil.refObjectsHaveUpdates(roleRefs, roleRef)) {
            userService.updateRoleRefs(user);
        }
    }

}
