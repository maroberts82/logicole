package logicole.servers.report.business;


import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.report.ExportFileInfo;
import logicole.common.datamodels.report.ReportContainer;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.*;
import net.sf.jasperreports.engine.export.oasis.JROdsExporter;
import net.sf.jasperreports.engine.export.oasis.JROdtExporter;
import net.sf.jasperreports.engine.export.ooxml.JRDocxExporter;
import net.sf.jasperreports.engine.export.ooxml.JRPptxExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.Exporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import org.apache.commons.lang3.ArrayUtils;
import org.jboss.vfs.VFS;
import org.jboss.vfs.VirtualFile;

import javax.enterprise.context.ApplicationScoped;
import javax.validation.constraints.NotNull;
import javax.ws.rs.core.MediaType;
import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;


@ApplicationScoped
public class ReportManager extends BaseManager {
    private static final String HTML = "html";
    private static final String PDF = "pdf";
    private static final String CSV = "csv";
    private static final String XML = "xml";
    private static final String XLSX = "xlsx";
    private static final String RTF = "rtf";
    private static final String XLS = "xls";
    private static final String ODT = "odt";
    private static final String ODS = "ods";
    private static final String DOCX = "docx";
    private static final String PPTX = "pptx";

    @Override
    public HealthCheckResult checkHealth() {
        return super.checkHealth(false);
    }

    public ExportFileInfo generate(@NotNull ReportContainer reportContainer) {
        ExportFileInfo exportFileInfo;

        JasperReport jasperReport = compile(reportContainer.reportDir, reportContainer.reportName);
        JasperPrint jasperPrint = fill(jasperReport, reportContainer);
        ByteArrayOutputStream output = export(jasperPrint, reportContainer.reportType, reportContainer.reportDir);
        exportFileInfo = getExportFileInfo(jasperPrint, reportContainer.reportType);
        exportFileInfo.setFileContent(ArrayUtils.toObject(output.toByteArray()));

        return exportFileInfo;
    }

    private JasperReport compile(String module, String reportName) {
        JasperReport jasperReport;
        String fileRelativePath = "reports" + '/' + module.trim().toLowerCase() + '/' + reportName.trim() + ".jrxml";
        String compiledReportPath = getFilePhysicalPath(fileRelativePath);

        logger.info("JasperReport: fileRelativePath "+fileRelativePath);
        logger.info("JasperReport: module :  "+module.trim().toLowerCase() );
        logger.info("JasperReport: report name :  "+reportName.trim() );
        logger.info("JasperReport: compiledReportPath :  "+compiledReportPath );

        if (compiledReportPath == null) {
            throw new ApplicationException("Unable to get the absolutePathToFile");
        }

        try {
            jasperReport = JasperCompileManager.compileReport(compiledReportPath);
        } catch (JRException e) {
            logger.error("JasperCompileManager.compileReport error: " + e.getMessage());
            throw new ApplicationException("Unable to compile report");
        }

        return jasperReport;
    }

    private String getFilePhysicalPath(String fileName) {
        URL reportURL = Thread.currentThread().getContextClassLoader().getResource(fileName);
        if (reportURL == null) {
            throw new ApplicationException("Unable to get report URL");
        }
        logger.info("JasperReport: reportURL :  "+reportURL );

        String absolutePathToFile = null;
        try {
            VirtualFile jbossVirtualFile = VFS.getChild(reportURL.toURI());
            File fileSystemFile = jbossVirtualFile.getPhysicalFile();
            if (fileSystemFile.exists())
                absolutePathToFile = fileSystemFile.getPath();

            logger.info("JasperReport: jbossVirtualFile :  "+jbossVirtualFile );
            logger.info("JasperReport: fileSystemFile :  "+fileSystemFile );
            logger.info("JasperReport: absolutePathToFile :  "+absolutePathToFile );

        } catch (IOException | URISyntaxException e1) {
            throw new ApplicationException("Exception while getting virtual file");
        }

        return absolutePathToFile;
    }


    private JasperPrint fill(JasperReport jasperReport, ReportContainer reportContainer) {
        JasperPrint jasperPrint;

        try {
            jasperPrint = JasperFillManager.fillReport(jasperReport, reportContainer.params, new JREmptyDataSource());
        } catch (JRException e) {
            logger.error("JasperFillManager.fillReport error: " + e.getMessage());
            throw new ApplicationException("Unable to fill report");
        }

        return jasperPrint;
    }

    private ExportFileInfo getExportFileInfo(JasperPrint jasperPrint, String format) {
        String exportFileName = jasperPrint.getName();
        String contentType = MediaType.APPLICATION_OCTET_STREAM;
        switch (format) {
            case HTML:
                exportFileName += ".html";
                contentType = MediaType.TEXT_HTML;
                break;
            case CSV:
                exportFileName += ".cvs";
                contentType = MediaType.TEXT_PLAIN;
                break;

            case XML:
                exportFileName += ".xml";
                contentType = MediaType.APPLICATION_XML;
                break;

            case XLSX:
                exportFileName += ".xls";
                contentType = "application/vnd.ms-excel";
                break;

            case PDF:
                exportFileName += ".pdf";
                contentType = "application/pdf";
                break;

            default:
        }

        return new ExportFileInfo(exportFileName, contentType);
    }

    private ByteArrayOutputStream export(JasperPrint jasperPrint, String format, String module) {
        final Exporter exporter;
        final ByteArrayOutputStream out = new ByteArrayOutputStream();
        boolean html = false;
        String exportFileName = getFilePhysicalPath("reports" + "/" + module.trim().toLowerCase() + "/");
        exportFileName += jasperPrint.getName();

        try {
            switch (format) {
                case HTML:
                    exporter = new HtmlExporter();
                    exportFileName += ".html";
                    html = true;
                    final Map<String, String> images = new HashMap<>();
                    SimpleHtmlExporterOutput htmlOutput = new SimpleHtmlExporterOutput(out);
                    htmlOutput.setImageHandler(new HtmlResourceHandler() {

                        @Override
                        public void handleResource(String id, byte[] data) {
                            images.put(id, "data:image/gif;base64," + Base64.getEncoder().encodeToString(data));
                        }

                        @Override
                        public String getResourcePath(String id) {
                            return images.get(id);
                        }
                    });

                    exporter.setExporterOutput(htmlOutput);
                    break;

                case CSV:
                    exporter = new JRCsvExporter();
                    exportFileName += ".cvs";
                    break;

                case XML:
                    exporter = new JRXmlExporter();
                    exportFileName += ".xml";
                    break;

                case PDF:
                    exporter = new JRPdfExporter();
                    exportFileName += ".pdf";
                    break;

                case XLSX:
                    exporter = new JRXlsxExporter();
                    exportFileName += ".xls";
                    break;

                case RTF:
                    exporter = new JRRtfExporter();
                    exportFileName += ".rtf";
                    break;

                case XLS:
                    exporter = new JRXlsExporter();
                    exportFileName += ".xls";
                    break;

                case ODT:
                    exporter = new JROdtExporter();
                    exportFileName += ".odt";
                    break;

                case ODS:
                    exporter = new JROdsExporter();
                    exportFileName += ".ods";
                    break;

                case DOCX:
                    exporter = new JRDocxExporter();
                    exportFileName += ".docx";
                    break;

                case PPTX:
                    exporter = new JRPptxExporter();
                    exportFileName += ".pptx";
                    break;

                default:
                    throw new JRException("Unknown report format: " + format);
            }

            if (!html) {
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(out));
            }

            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.exportReport();

        } catch (JRException e1) {
            logger.error(e1.getMessage());
        }

        byte[] bytes = out.toByteArray();

        try (OutputStream fileOutput = new FileOutputStream(new File(exportFileName))) {
            fileOutput.write(bytes);
        } catch (IOException e) {
            logger.error(e.getMessage());
        }

        return out;
    }

}

