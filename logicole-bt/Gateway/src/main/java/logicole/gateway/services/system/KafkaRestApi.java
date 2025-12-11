package logicole.gateway.services.system;

import io.swagger.annotations.Api;
import logicole.common.kafka.EKafkaTopic;
import logicole.common.kafka.KafkaServerConsumerGroup;
import logicole.common.kafka.KafkaServerNode;
import logicole.common.kafka.KafkaServerTopic;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import java.util.List;

@Api(tags = {"Kafka"})
@ApplicationScoped
@Path("/kafka")
public class KafkaRestApi extends ExternalRestApi<KafkaService> {

    @GET
    @Path("/createKafkaTestRecords")
    public void createKafkaTestRecords(@QueryParam("topicName") String topicName, @QueryParam("numberOfRecords") int numberOfRecords) {
        service.createKafkaTestRecords(topicName, numberOfRecords);
    }

    @GET
    @Path("/getKafkaServerTopics")
    public List<KafkaServerTopic> getKafkaServerTopics() {
        return service.getKafkaServerTopics();
    }

    @GET
    @Path("/getKafkaBrokers")
    public List<KafkaServerNode> getKafkaBrokers(){
        return service.getKafkaBrokers();
    }

    @GET
    @Path("/getKafkaServerConsumerGroups")
    public List<KafkaServerConsumerGroup> getKafkaServerConsumerGroups(){
        return service.getKafkaServerConsumerGroups();
    }

    @GET
    @Path("/createKafkaServerTopic")
    public void createKafkaServerTopic(@QueryParam("topicName") String topicName, @QueryParam("numPartitions") int numPartitions, @QueryParam("replicationFactor") int replicationFactor) {
        service.createKafkaServerTopic(topicName, numPartitions, replicationFactor);
    }

    @GET
    @Path("/deleteKafkaServerTopic")
    public void deleteKafkaServerTopic(@QueryParam("topicName") String topicName) {
        service.deleteKafkaServerTopic(topicName);
    }

    @GET
    @Path("/deleteKafkaServerConsumerGroup")
    public void deleteKafkaServerConsumerGroup(@QueryParam("groupId") String groupId) {
        service.deleteKafkaServerConsumerGroup(groupId);
    }

}
