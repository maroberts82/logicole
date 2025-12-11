/*\
- import the collections from the seed data (make sure mongo is running)
- open Robo3T
- open one of the collections in the database you want to update
- copy the below and paste it in the query window at the top of the window.
- press F5 to execute
- this process will update all collections in the database
 */
var names = db.getCollectionNames();
print ("Collections - " + names);
names.forEach( function(collectionName) {
    var count = 0;
    print ("processing collection - " + collectionName);
    db.getCollection(collectionName).find({'_metadata':{$exists:false}}).forEach(function(doc) {
		doc._metadata = {};
		if ((doc._isDeleted != undefined) && doc._isDeleted) {
			doc._metadata.isDeleted = doc._isDeleted;
		}
		if (doc.refHash != undefined) {
			doc._metadata.refHash = doc.refHash;
		}
		if (doc.modifiedDate != undefined) {
			doc._metadata.modifiedDate = doc.modifiedDate;
		}
		if (doc.modifiedMillis != undefined) {
			doc._metadata.modifiedMillis = doc.modifiedMillis;
		}
		if (doc.createdDate != undefined) {
			doc._metadata.createdDate = doc.createdDate;
		}
		if (doc.createdMillis != undefined) {
			doc._metadata.createdMillis = doc.createdMillis;
		}
		
	   db.getCollection(collectionName).save(doc);
	   count = count + 1; 
    })
    db.getCollection(collectionName).updateMany({},{$unset:{"_isDeleted":"","refHash":"","modifiedDate":"","modifiedMillis":"","createdDate":"","createdMillis":""}});
    print ("processed for " + collectionName + " - " + count);	
})


