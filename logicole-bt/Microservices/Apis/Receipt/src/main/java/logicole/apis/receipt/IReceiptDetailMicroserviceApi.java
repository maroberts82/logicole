package logicole.apis.receipt;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.realpropertysection.Section;
import logicole.common.datamodels.receipt.DueIn;
import logicole.common.datamodels.receipt.ReceiptDetail;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/receiptDetail")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IReceiptDetailMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/createReceiptDetail")
    ReceiptDetail createReceiptDetail(ReceiptDetail receiptDetail);


    @POST
    @Path("/updateReceiptDetail")
    ReceiptDetail updateReceiptDetail(ReceiptDetail receiptDetail);

    @GET
    @Path("/getReceiptDetailByDueInId")
    ReceiptDetail getReceiptDetailByDueInId(@QueryParam("id") String id);

    @POST
    @Path("/saveNote")
    ReceiptDetail saveNote(@QueryParam("id") String id, Note note);

    @GET
    @Path("/removeNote")
    ReceiptDetail removeNote(@QueryParam("id") String id, @QueryParam("noteId") String noteId);

    @POST
    @Path("/saveAttachment")
    Attachment saveAttachment(@QueryParam("id") String id, Attachment attachment);

    @POST
    @Path("/removeAttachment")
    ReceiptDetail removeAttachment(@QueryParam("id") String id, @QueryParam("fileId") String fileId);

    @GET
    @Path("/getMaxAttachmentSize")
    Integer getMaxAttachmentSize();

    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();

}
