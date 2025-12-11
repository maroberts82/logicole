rs.initiate();

rs.add("localhost:27018")
rs.add("localhost:27019")

cfg = rs.conf();

cfg.members.forEach( function (mem) {
    if (mem.host == "localhost:27017") {
          mem.priority = 2;
    }
});

rs.reconfig(cfg, {"force": true});
