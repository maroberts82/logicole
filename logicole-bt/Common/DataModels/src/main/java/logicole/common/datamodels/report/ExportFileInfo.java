package logicole.common.datamodels.report;


import javax.ws.rs.core.MediaType;

public class ExportFileInfo {
	public String exportFileName;
	public String contentType = MediaType.APPLICATION_OCTET_STREAM;
	public Byte[] fileContent;
	public int contentSize;

	public ExportFileInfo () {}
	
	public ExportFileInfo(String fileName, String type) {
		exportFileName = fileName;
		contentType = type;
	}
	
	public void setFileContent(Byte[] fileContent) {
		this.fileContent = fileContent;
		this.contentSize = fileContent.length;
	}
	
	
	
}
