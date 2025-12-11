package logicole.common.datamodels.slep;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class UserProfileInfo {
	private SlepUserProfile slepUserProfile;
	private AppUserProfile appUserProfile;
	
	public UserProfileInfo() {}
	
	public UserProfileInfo(AppUserProfile appUserProfile) {
		this(appUserProfile, null);
	}
	
	public UserProfileInfo(AppUserProfile appUserProfile, SlepUserProfile slepUserProfile) {
		this.appUserProfile = appUserProfile;
		this.slepUserProfile = slepUserProfile;
	}
	
	public SlepUserProfile getSlepUserProfile() {
		return slepUserProfile;
	}
	public void setSlepUserProfile(SlepUserProfile slepUserProfile) {
		this.slepUserProfile = slepUserProfile;
	}
	public AppUserProfile getAppUserProfile() {
		return appUserProfile;
	}
	public void setAppUserProfile(AppUserProfile appUserProfile) {
		this.appUserProfile = appUserProfile;
	}
	
	@JsonIgnore
	public String getUserFullName() {
		AppUserProfile user = getAppUserProfile();
		return user.lastName + ", " + user.firstName;
	}
	
}
