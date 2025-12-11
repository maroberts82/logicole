package logicole.servers.system.business;

import logicole.common.datamodels.VersionInformation;
import logicole.common.datamodels.history.ApplicationHistory;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.system.*;
import logicole.common.datamodels.system.frequency.Frequency;
import logicole.common.datamodels.system.frequency.FrequencyRef;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.configuration.FileConfiguration;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.FileUtil;
import logicole.common.kafka.EKafkaTopic;
import logicole.common.kafka.KafkaClient;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.*;
import logicole.servers.system.datamodel.DeploymentHistory;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.reflections.Reflections;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.servlet.ServletContext;
import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.*;
import java.util.jar.Manifest;

@ApplicationScoped
public class SystemManager extends BaseManager {

    protected static final String IMPLEMENTATION_VERSION = "Implementation-Version";
    protected static final String BUILD_TIME = "Build-Time";
    private static final String EMAIL_TEMPLATE_FILE_NAME = "EmailNotification.html";

    private static final String TEMPLATE_VAR_EMAIL = "@EMAIL";
    private static final String TEMPLATE_VAR_SUBMISSION_DATE = "@SUBMISSION_DATE";
    private static final String TEMPLATE_VAR_SUBMITTER = "@SUBMITTER";
    private static final String DUPLICATE_ITEM_ERROR_MESSAGE = "Attributes must be unique and cannot contain duplicates";

    @Inject
    private ServletContext servletContext;
    @Inject
    private UniqueIdDao uniqueIdDao;
    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private DeploymentHistoryDao deploymentHistoryDao;
    @Inject
    private ApplicationHistoryDao applicationHistoryDao;
    @Inject
    private FileUtil fileUtil;
    @Inject
    private InitializationRoutineDao initializationRoutineDao;
    @Inject
    private FrequencyDao frequencyDao;
    @Inject
    private EnumCollectionsDao enumCollectionsDao;
    @Inject
    private ConfigurationManagerFactory configurationManagerFactory;
    @Inject
    KafkaClient kafkaClient;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = deploymentHistoryDao;
    }

    @Override
    protected void onInitialized() {
        super.onInitialized();

//        kafkaClient.createConsumerGroup(EKafkaTopic.LogiColeTestTopic, "Test Topic Consumer Group", 3, Duration.ofSeconds(3),
//        true, this::logKafkaTestMessage);
    }

    Manifest getManifest() throws IOException {
        Manifest manifest = null;
        try (InputStream inputStream = servletContext.getResourceAsStream("/META-INF/MANIFEST.MF")) {
            manifest = new Manifest(inputStream);
        }
        return manifest;
    }

    public NewIdValue getNewUniqueId(EUniqueIdType uniqueIdType) {
        UniqueId uniqueId = uniqueIdDao.getNewUniqueId(uniqueIdType);

        if (uniqueId == null) {
            uniqueId = new UniqueId();
            uniqueIdDao.insert(uniqueId);
        }

        Integer value = uniqueId.getFundingNodeId();
        return new NewIdValue(Integer.toString(value));
    }

    public VersionInformation getDatabaseVersionInformation() {
        DeploymentHistory history = null;

        List<DeploymentHistory> histories = deploymentHistoryDao.getDeploymentHistories();
        for (DeploymentHistory deploymentHistory : histories) {
            deploymentHistory.setNumericNameValues();
            if (history == null) {
                history = deploymentHistory;
            }
            if (deploymentHistory.compareTo(history) > 0) {
                history = deploymentHistory;
            }
        }
        VersionInformation vi = new VersionInformation();
        if (history != null) {
            if (!history.issues.isEmpty()) {
                Date date = history.issues.get(0).issueDateTime;
                vi.buildDate = EDateTimeFormat.FRIENDLY.format(date);
            }
            vi.logicoleVersion = history.releaseTag;
            vi.componentType = "Database";
            vi.implementationVersion = history.name;
            vi.name = "Database";
        }

        return vi;
    }

    String getTemplate(String templateName) {
        String emailTemplate;
        try {
            emailTemplate = fileUtil.getClasspathFileString(templateName);
        } catch (IOException e) {
            throw new ApplicationException("Could not load " + templateName + " from class path", e);
        }
        return emailTemplate;
    }

    public EmailMessage getTestEmailMessage(String emailId) {
        EmailMessage emailMessage = new EmailMessage();
        String submitterName = "Logicole Admin";
        String emailTemplate = getTemplate(EMAIL_TEMPLATE_FILE_NAME);

        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_EMAIL, emailId);
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMISSION_DATE, new Date().toString());
        emailTemplate = emailTemplate.replaceFirst(TEMPLATE_VAR_SUBMITTER, submitterName);

        emailMessage.subject = "Logicole Test Email Message";
        emailMessage.from = submitterName;
        emailMessage.to.add(emailId);
        emailMessage.body = emailTemplate;

        return emailMessage;
    }

    public void saveApplicationHistory(ApplicationHistory history) {
        applicationHistoryDao.insert(history);
    }

    public List<FileConfiguration> getAllConfigurations() {
        return configurationManager.getAll();
    }

    public Map<String, InitializationRoutine> getInitializationRoutines() {
        Map<String, InitializationRoutine> map = new HashMap<>();
        List<InitializationRoutine> all = initializationRoutineDao.findAll();
        all.forEach(ir -> map.put(ir.identifier, ir));
        return map;
    }

    public void recordInitializationResults(List<InitializationRoutine> initializationRoutines) {
        initializationRoutines.forEach(ir -> {
            if (ir.getId() == null) {
                initializationRoutineDao.insert(ir);
            } else {
                initializationRoutineDao.update(ir);
            }
        });
    }

    public List<FrequencyRef> getAllFrequencyRefs() {
        List<Frequency> frequencies = frequencyDao.findAll();
        List<FrequencyRef> refs = new ArrayList<>();
        for (Frequency frequency : frequencies) {
            refs.add(frequency.getRef());
        }
        return sortFrequencyChronological(refs);
    }

    public Frequency addFrequency(Frequency frequency) {
        if (this.doesFrequencyNameExist(frequency, false)) {
            throw new ApplicationException(DUPLICATE_ITEM_ERROR_MESSAGE);
        }
        return frequencyDao.insert(frequency);
    }

    public Frequency updateFrequency(Frequency frequency) {
        if (this.doesFrequencyNameExist(frequency, true)) {
            throw new ApplicationException(DUPLICATE_ITEM_ERROR_MESSAGE);
        }
        return frequencyDao.update(frequency);
    }

    public void deleteFrequency(Frequency frequency) {
        deleteFrequency(frequency.getId());
    }

    public void deleteFrequency(String frequencyId) {
        Frequency frequency = frequencyDao.findById(frequencyId);
        if (frequency != null) {
            frequencyDao.delete(frequency);
        }
    }

    public Frequency getFrequencyById(String id) {
        return frequencyDao.findById(id);
    }

    public Frequency getFrequencyByName(String frequency) {
        return frequencyDao.findByNameIgnoreCase(frequency);
    }

    private boolean doesFrequencyNameExist(Frequency frequency, boolean updating) {
        return frequencyDao.doesNameExist(frequency, updating);
    }

    public void loadFrequency(Frequency frequency) {
        Frequency persistedFreq = frequencyDao.findById(frequency.getId());
        if (persistedFreq == null) {
            frequencyDao.insert(frequency, false);
        } else {
            updateFrequency(frequency);
        }
    }

    public List<FrequencyRef> sortFrequencyChronological(List<FrequencyRef> refs) {
        List<FrequencyRef> sortedRefs = new ArrayList<>();
        List<FrequencyRef> annualRefs = new ArrayList<>();
        List<FrequencyRef> monthlyRefs = new ArrayList<>();
        List<FrequencyRef> weeklyRefs = new ArrayList<>();
        List<FrequencyRef> dailyRefs = new ArrayList<>();
        for (FrequencyRef ref : refs) {
            switch (ref.recurrenceType) {
                case ANNUALLY:
                    annualRefs.add(ref);
                    break;
                case MONTHLY:
                    monthlyRefs.add(ref);
                    break;
                case WEEKLY:
                    weeklyRefs.add(ref);
                    break;
                case DAILY:
                    dailyRefs.add(ref);
                    break;
                default:
                    break;
            }
        }
        List<List<FrequencyRef>> optionsList = Arrays.asList(dailyRefs, weeklyRefs, monthlyRefs, annualRefs);
        for (List<FrequencyRef> refList : optionsList) {
            refList.sort(Comparator.comparing(e -> e.recurEvery));
            sortedRefs.addAll(refList);
        }
        return sortedRefs;
    }

    public void updateEnumCollections() {
        Reflections reflections = new Reflections("logicole.common.datamodels");

        Set<Class<? extends Enum>> enumSubTypes = reflections.getSubTypesOf(Enum.class);
        enumSubTypes.stream()
                .filter(t -> !t.getName().contains("UidDocument") && !t.getName().contains("EHDataType"))
                .forEach(t -> enumCollectionsDao.updateEnumCollection(t));
    }

    private void logKafkaTestMessage(ConsumerRecord consumerRecord) {
        if (consumerRecord.value().toString().contains("Test Record 8 ")){
            logger.debug("Received Bad Kafka Test Message: {}", consumerRecord);
            throw new RuntimeException("Test Exception");
        }else{
            logger.debug("Received Good Kafka Test Message: {}", consumerRecord);
        }
    }

}
