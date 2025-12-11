package logicole.common.datamodels.space.lookupdata;


public class SpaceCode implements Comparable<SpaceCode>{
    public String code;
    public String description;
    
	@Override
	public int compareTo(SpaceCode o) {
		return this.code.compareToIgnoreCase(o.code);
	}

}
