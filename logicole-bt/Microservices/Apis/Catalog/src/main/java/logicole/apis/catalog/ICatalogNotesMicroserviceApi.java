package logicole.apis.catalog;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.catalog.CatalogNote;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;


@Path("/catalogNotes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICatalogNotesMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getNotesByAssociatedRecordId")
    List<CatalogNote> getNotesByAssociatedRecordId(@QueryParam("associatedRecordId") String associatedRecordId);

    @POST
    @Path("/addNote")
    CatalogNote addNote(CatalogNote newNote);

    @POST
    @Path("/deleteNote")
    Integer deleteNote(CatalogNote newNote);

    @POST
    @Path("/updateNote")
    CatalogNote updateNote(CatalogNote newNote);

}
