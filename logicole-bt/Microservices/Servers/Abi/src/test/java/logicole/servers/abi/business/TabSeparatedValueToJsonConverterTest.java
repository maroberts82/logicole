package logicole.servers.abi.business;

import logicole.common.general.util.string.StringUtil;
import logicole.servers.abi.dao.staging.CommodityTypeDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@RunWith(MockitoJUnitRunner.class)
public class TabSeparatedValueToJsonConverterTest {

    @InjectMocks
    private TabSeparatedValueToJsonConverter mgr;

    @Test
    public void testConvert() {
        String inputFile = "spanky.input.tsv";
        String outputFile = "spanky.output.json";
        boolean changeCaseToProperCase = true;
        try {
            safeDelete(inputFile);
            createTsv(inputFile);
            mgr.convert(inputFile, outputFile, changeCaseToProperCase);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
        } finally {
            safeDelete(inputFile);
            safeDelete(outputFile);
        }
    }


    @Test
    public void testConvertItemResearch() {
        String inputFile = "spanky.input.tsv";
        String outputFile = "spanky.output.json";
        boolean changeCaseToProperCase = true;
        try {
            safeDelete(inputFile);
            createTsv(inputFile);
            mgr.convertItemResearch(inputFile, outputFile, changeCaseToProperCase);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
            ex.printStackTrace();
        } finally {
            safeDelete(inputFile);
            safeDelete(outputFile);
        }
    }

    private void createTsv(String inputFile) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(inputFile), StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeHeader(writer);
            for (int i = 0; i < 5; i++) {
                writeDetailLine(writer, i);
            }
        } catch (IOException ex) {
            Assert.fail("Could not create TSV File.");
        }
    }

    private void writeDetailLine(BufferedWriter writer, int i) {
        try {
            StringBuilder sb = new StringBuilder(100);
            sb.append(((Integer)(i * 100)).toString());
            sb.append("\t");
            sb.append("EPI" + i);
            sb.append("\t");
            sb.append("Manufacturer Name " + i);
            sb.append("\t");
            sb.append("This is a short description for record " + i);
            sb.append("\r\n");
            String line = sb.toString();
            writer.write(line);
            writer.flush();
        } catch (Exception ex) {
            Assert.fail("Error writing header.");
        }
    }

    private void writeHeader(BufferedWriter writer) {
        try {
            StringBuilder sb = new StringBuilder(100);
            sb.append(StringUtil.doubleQuote("ID"));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote("Enterprise Product Identifier"));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote("Manufacturer Name"));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote("Short Item Description"));
            sb.append("\r\n");
            String line = sb.toString();
            writer.write(line);
            writer.flush();
        } catch (Exception ex) {
            Assert.fail("Error writing header.");
        }
    }

    private void safeDelete(String tempFileName) {
        try {
            Files.deleteIfExists(Paths.get(tempFileName));
        } catch (Exception ex) {
        }
    }

}
