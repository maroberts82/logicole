package logicole.common.datamodels.realpropertyproject.lookupdata.project;

import com.fasterxml.jackson.annotation.JsonValue;

public enum EProjectChecklistDescription {

        COORDINATEUTILITYOUTAGE("Coordinate Utility Outage"),
        DEVELOPINTERIMLIFESAFETYMEASURES("Develop Interim Life Safety Measures"),
        DEVELOPPHASINGPLAN("Develop Phasing Plan"),
        DEVELOPTRAININGPLAN("Develop Training Plan"),
        DEVELOPTRANSITIONPLAN("Develop Transition Plan"),
        ESTABLISHWARRANTIES("Establish Warranties"),
        IDENTIFYENVIRONMENTALCONCERNS("Identify Environmental Concerns"),
        IDENTIFYEQUIPMENTACQUISITION("Identify Equipment Acquisition"),
        IDENTIFYPERMITSREQUIRED("Identify Permits Required"),
        IDENTIFYPROJECTCOMPLETEDMILESTONE("Identify Project Completed Milestone"),
        ISSUESAFETYNOTICES("Issue Safety Notices"),
        ORDERGFE("Order GFE"),
        PLANBUILDINGACTIVATION("Plan Building Activation"),
        PLANDEDICATIONCEREMONY("Plan Dedication Ceremony"),
        PLANGROUNDBREAKINGCEREMONY("Plan Ground Breaking Ceremony"),
        UPDATEBUILDINGINVENTORY("Update Building Inventory"),
        UPDATEFSIRECORDS("Update FSI Records"),
        UPDATEROOMINVENTORY("Update Room Inventory"),
        UPDATERPIERECORDS("XXX-Update Rpie Records"),
        UPDATEVENDORDATA("XXX-Update Vendor Data"),
        UPDATEWARRANTIES("XXX-Update Warranties"),
        UTILITIESCOORDINATIONOUTAGE("XXX-Utilities Coordination/outage"),
        WARRANTIES("XXX-Warranties"),
        DA_FORM_4283_STATUS("DA Form 4283 Status"),
        OTHER("Other");

        public final String displayText;

        EProjectChecklistDescription(String displayText) {
            this.displayText = displayText;
        }

        @JsonValue
        public String getJsonValue() {
            return this.displayText;
        }

}

