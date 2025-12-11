package logicole.common.datamodels.slep;

public class LotNumberIdentifier {

	private String nsn;
	private String lotNum;
	
	public LotNumberIdentifier(String nsn, String lotNum) {
		this.nsn = nsn;
		this.lotNum = lotNum;
	}
	
	public LotNumberIdentifier(SlepLotNumber info) {
		this.nsn = info.slepCatalogRef.nsn;
		this.lotNum = info.lotNum;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((lotNum == null) ? 0 : lotNum.hashCode());
		result = prime * result + ((nsn == null) ? 0 : nsn.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		
		if (obj == null) {
			return false;
		}
		
		if (getClass() != obj.getClass()) {
			return false;
		}
		
		LotNumberIdentifier other = (LotNumberIdentifier) obj;
		if (lotNum == null) {
			if (other.lotNum != null) {
				return false;
			}
		} else if (!lotNum.equals(other.lotNum)) {
			return false;
		}
		
		if (nsn == null) {
			if (other.nsn != null) {
				return false;
			}
		} else if (!nsn.equals(other.nsn)) {
			return false;
		}
		
		return true;
	}

	public String getNsn() {
		return nsn;
	}

	public void setNsn(String nsn) {
		this.nsn = nsn;
	}

	public String getLotNum() {
		return lotNum;
	}

	public void setLotNum(String lotNum) {
		this.lotNum = lotNum;
	}
}
