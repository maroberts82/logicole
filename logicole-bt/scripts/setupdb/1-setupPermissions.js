db.getCollection('Permission').find().forEach(function (permDoc) {
	if (permDoc.endpoints != null) {
		permDoc.endpointRefs = [];
		permDoc.endpoints.forEach(function (endpoint) {
            if (endpoint != null && endpoint.$id != null) {
				var ep = db.getCollection('Endpoint').findOne({ _id: endpoint.$id}, { businessMethod: 1 });
				if (ep == null) {
					print("Did not find doc for id " + ep._id);
				} else {
					permDoc.endpointRefs.push({"id": ep._id.valueOf(), "businessMethod": ep.businessMethod});
				}
			}
		})
		delete (permDoc.endpoints);
    }
	if (permDoc.states != null) {
		permDoc.stateRefs = [];
		permDoc.states.forEach(function (state) {
            if (state != null && state.$id != null) {
				var st = db.getCollection('State').findOne({ _id: state.$id}, { name: 1 });
				if (st == null) {
					print("Did not find doc for id " + state._id);
				} else {
					permDoc.stateRefs.push({"id": st._id.valueOf(), "name": st.name});
				}
			}
		})
		delete (permDoc.states);
    }
	if (permDoc.elements != null) {
		permDoc.elementRefs = [];
		permDoc.elements.forEach(function (element) {
            if (element != null && element.$id != null) {
				var elem = db.getCollection('Element').findOne({ _id: element.$id}, { name: 1 });
				if (elem == null) {
					print("Did not find doc for id " + element.$id);
				} else {
					permDoc.elementRefs.push({"id": elem._id.valueOf(), "name": elem.name});
				}
			}
		})
		delete (permDoc.elements);
    }
	db.getCollection('Permission').save(permDoc);
});