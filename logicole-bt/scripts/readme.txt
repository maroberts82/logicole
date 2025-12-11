Setup requirements
Install the following from software center
    - Wildfly - c:\workspace\Wildfly
    - Mongo - c:\Program Files\MongoDB

Setup will create
0. Nginx for 1.x 2.0
1. Wildfly to support 1.x development
2. Wildfly to support 2.0 development
3. Mongo to support 1.x development
4. Mongo to support 2.0 development

configuration comes from logicole-bt/config/local

there are files in the scripts/run directory that simplify


Startup scripts in this directory:
    - start.cmd - Starts Nginx, MongoDB and Wildfly. (MongoDB in standalone mode).

    - startWithMongoReplset.cmd - Same as start.cmd but starts MongoDB in replica set mode (single-node replica set...needed to run change streams).