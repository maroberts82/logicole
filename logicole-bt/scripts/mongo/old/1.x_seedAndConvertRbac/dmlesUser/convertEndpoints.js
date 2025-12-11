db = db.getSiblingDB('dmlesUser')
db.Permission.find().forEach(function (permDoc) {
	if (permDoc.endpoints != null) {
		permDoc.endpointRefs = [];
		permDoc.endpoints.forEach(function (endpoint) {
            if (endpoint != null && endpoint.$id != null) {
				var ep = db.Endpoint.findOne({ _id: endpoint.$id}, { businessMethod: 1 });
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
				var st = db.State.findOne({ _id: state.$id}, { name: 1 });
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
				var elem = db.Element.findOne({ _id: element.$id}, { name: 1 });
				if (elem == null) {
					print("Did not find doc for id " + element.$id);
				} else {
					permDoc.elementRefs.push({"id": elem._id.valueOf(), "name": elem.name});
				}
			}
		})
		delete (permDoc.elements);
    }
	db.Permission.save(permDoc);
});
db.Permission.find({'endpointRefs.businessMethod': /Manager/}).forEach(function(p,i){
    p.endpointRefs.forEach(function(r,j) {
		r.businessMethod = r.businessMethod.replace('Manager','Service');
	});
    db.Permission.save(p);
  }
);
db.Endpoint.find({'businessMethod': /Manager/}).forEach(function(e,i){
    e.businessMethod = e.businessMethod.replace('Manager','Service');
    db.Endpoint.save(e);
  }
);

db.AppUserProfile.update({},{$unset: {userType:1}},{multi: true});
db.AppUserProfile.update({},{$unset: {dodaac:1}},{multi: true});
db.AppUserProfile.update({},{$unset: {serviceCode:1}},{multi: true});
db.AppUserProfile.update({},{$unset: {regionCode:1}},{multi: true});
db.AppUserProfile.update({},{$unset: {appProfileType:1}},{multi: true});
db.AppUserProfile.update({},{$unset: {realEstateSite:1}},{multi: true});
