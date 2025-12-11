package logicole.common.datamodels.slep;


import javax.enterprise.context.RequestScoped;

@RequestScoped
public class RequestDataInSlep {

	public static final String SLEP_CURRENT_USER =  "SlepCurrentUser";
	
    private AppUserProfile currentSlepUserRef = null;

    public AppUserProfile getCurrentSlepUserRef() {
        return currentSlepUserRef;
    }

    public void setCurrentSlepUserRef(AppUserProfile currentSlepUserRef) {
        this.currentSlepUserRef = currentSlepUserRef;
    }

    public boolean hasCurrentSlepUserRef () {
        return currentSlepUserRef != null;
    }
}
