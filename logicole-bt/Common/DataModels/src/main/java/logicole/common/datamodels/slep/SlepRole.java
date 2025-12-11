package logicole.common.datamodels.slep;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SlepRole {
	public String id;
	public String name;
	public String description;

	public boolean isServiceSelectable;
	public boolean isDodaacSelectable;
	public boolean isDodaacMultiSelectable;
	
	public SlepRole() {}
	public SlepRole(String id, String name, String description) {
		this.id = id;
		this.name = name;
		this.description = description;
	}

	public String getId() {
		return id;
	}
	
	public void applySelectableRule(boolean isServiceSelectable, boolean isDodaacSelectable, boolean isDodaacMultiSelectable) {
		this.isServiceSelectable = isServiceSelectable;
		this.isDodaacSelectable = isDodaacSelectable;
		this.isDodaacMultiSelectable = isDodaacMultiSelectable;
	}
}
