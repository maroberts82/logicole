package logicole.gateway.services.assemblage.logging;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.assemblage.ChangeLog;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class AMLogger {

    public void logAssemblageChange(Assemblage assemblage, String fieldChanged, String oldValue, String newValue, CurrentUserBT currentUserBT) {
        if(!StringUtil.safeEqualsIgnoreCase(oldValue, newValue)) {
            assemblage.changeLog.add(logChange(fieldChanged, oldValue, newValue, currentUserBT));
        }
    }

    public void logAssemblageItemChange(AssemblageItem assemblageItem, String fieldChanged, String oldValue, String newValue, CurrentUserBT currentUserBT) {
        if(!StringUtil.safeEqualsIgnoreCase(oldValue, newValue)) {
            assemblageItem.changeLog.add(logChange(fieldChanged, oldValue, newValue, currentUserBT));
        }
    }

    public void logAssemblageFundChange(Assemblage currentAssemblage, Assemblage assemblage, String fieldChanged, String oldValue, String newValue, CurrentUserBT currentUserBT) {
        if(!StringUtil.safeEqualsIgnoreCase(oldValue, newValue)) {
            List<ChangeLog> changeLogs = currentAssemblage.changeLog;
            ChangeLog newLog = logChange(fieldChanged, oldValue, newValue, currentUserBT);
            changeLogs.add(newLog);

            assemblage.changeLog = new ArrayList<>();
            assemblage.changeLog = changeLogs;
        }
    }

    public ChangeLog logChange(String fieldChanged, String oldValue, String newValue, CurrentUserBT currentUserBT) {
        ChangeLog changeLog = new ChangeLog();
        changeLog.dateTime = new Date();
        changeLog.changedBy = currentUserBT.getCurrentUser().profile.getFullName();
        changeLog.fieldChanged = fieldChanged;
        changeLog.oldValue = oldValue;
        changeLog.newValue = newValue;
        return changeLog;
    }

}
