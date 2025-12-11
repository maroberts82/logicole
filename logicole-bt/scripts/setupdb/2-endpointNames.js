db.Permission.find({'endpointRefs.businessMethod': /Manager/}).forEach(function(p,i){
    p.endpointRefs.forEach(function(r,j) {
		r.businessMethod = r.businessMethod.replace('Manager','Service');
	});
    db.Permission.save(p);
}
);