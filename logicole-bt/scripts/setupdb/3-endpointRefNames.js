db.Endpoint.find({'businessMethod': /Manager/}).forEach(function(e,i){
    e.businessMethod = e.businessMethod.replace('Manager','Service');
    db.Endpoint.save(e);
}
);