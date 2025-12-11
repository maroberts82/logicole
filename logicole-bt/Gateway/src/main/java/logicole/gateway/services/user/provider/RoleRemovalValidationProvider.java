package logicole.gateway.services.user.provider;

import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.gateway.services.finance.PurchaseCardService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class RoleRemovalValidationProvider {

    @Inject
    ListUtil listUtil;
    @Inject
    PurchaseCardService purchaseCardService;

    public void validate(List<RoleRef> persisted, List<RoleRef>  modifled, String profileId) {
        validateFinance(persisted, modifled, profileId);
    }

    private void validateFinance(List<RoleRef> persisted, List<RoleRef> modifled, String profileId) {
        List<RoleRef> deletedRoles = listUtil.subtractList(persisted, modifled);
        List<String> roleIds = new ArrayList<>();
        deletedRoles.stream().forEach(role -> roleIds.add(role.id));

        String roleId = purchaseCardService.getConfigurationValue(PurchaseCardService.APPROVING_OFFICIAL_ROLE);

        if (roleIds.contains(roleId)) {
            List<PurchaseCard> cards = purchaseCardService.getActiveCardsForApprovingOfficial(profileId);
            if (cards.size() > 0) {
                throw new ApplicationException("The Purchase Card Approving Official role cannot be removed until this profile has no cards assigned");
            }
        }
    }
}
