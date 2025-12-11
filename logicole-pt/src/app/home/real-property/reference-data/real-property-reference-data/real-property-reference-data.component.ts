import {Component, OnInit} from '@angular/core';
import {SidePanelService} from '../../../../services/side-panel.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {SideNavItem} from '../../../../common-components/lc-side-nav/models/side-nav-item';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'real-property-reference-data',
  templateUrl: './real-property-reference-data.component.html',
  styles: []
})
export class RealPropertyReferenceDataComponent implements OnInit {

  public navItemsDrawingManagementLookups: SideNavItem[] = [
    {route: RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT_LOOKUP_FLOOR_PLAN_LAYER, isHeading: true, headingLevel: 3}
  ];

  public navItemsFacilityManagementLookups: SideNavItem[] = [
    {route: RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_DMIS_ID, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT_LOOKUP_FACILITY_ATTRIBUTE, isHeading: true, headingLevel: 3}
  ];

  public navItemsPlanManagementLookups: SideNavItem[] = [
    {route: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_CAPITAL_IMPROVEMENT, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_RPIR_PROJECT_TYPE, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_CODE, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_MILESTONE, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_PLAN_MANAGEMENT_LOOKUP_PROJECT_TYPE, isHeading: true, headingLevel: 3}
  ];

  public navItemsRequirementsLookups: SideNavItem[] = [
    {route: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CATEGORY, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_CODE, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_EXECUTION_METHOD, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_TYPE, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_REQUIREMENTS_LOOKUP_REQUIREMENT_WORK_METHOD, isHeading: true, headingLevel: 3}
  ];

  public navItemsSpaceManagementLookups: SideNavItem[] = [
    {route: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_CLEANING_REQUIREMENTS, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_HAZARD_TYPES, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_SPACE_TYPES, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ZONE_TYPES, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT_LOOKUP_ATTRIBUTE_TYPES, isHeading: true, headingLevel: 3}
  ];

  public navItemsSectionsLookups: SideNavItem[] = [
    {route: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_PAINT_TYPE, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_HIERARCHY, isHeading: true, headingLevel: 3},
    {route: RouteConstants.REAL_PROPERTY_SECTIONS_LOOKUP_COMPONENT_SUBTYPE_UNIT, isHeading: true, headingLevel: 3}
  ];

  public hasPermissionDrawing: boolean;
  public hasPermissionFacility: boolean;
  public hasPermissionPlan: boolean;
  public hasPermissionRequirement: boolean;
  public hasPermissionSpace: boolean;
  public hasPermissionSections: boolean;

  public drawingElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_DRAWING_MANAGEMENT_VIEW;
  public facilityElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_FACILITY_MANAGEMENT_VIEW;
  public plansElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_PLAN_MANAGEMENT_VIEW;
  public requirementsElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_REQUIREMENTS_VIEW;
  public spaceElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_SPACE_MANAGEMENT_VIEW;
  public sectionElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_SECTIONS_VIEW;

  constructor(public sidePanelService: SidePanelService,
              private permissionService: PermissionService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.hasPermissionDrawing = this.permissionService.checkElements(this.drawingElement);
    this.hasPermissionFacility = this.permissionService.checkElements(this.facilityElement);
    this.hasPermissionPlan = this.permissionService.checkElements(this.plansElement);
    this.hasPermissionRequirement = this.permissionService.checkElements(this.requirementsElement);
    this.hasPermissionSpace = this.permissionService.checkElements(this.spaceElement);
    this.hasPermissionSections = this.permissionService.checkElements(this.sectionElement);

    if (this.hasPermissionDrawing) {
      this.stateNavigationService.navigateToState(this.navItemsDrawingManagementLookups[0].route);
    } else if (this.hasPermissionFacility) {
      this.stateNavigationService.navigateToState(this.navItemsFacilityManagementLookups[0].route);
    } else if (this.hasPermissionPlan) {
      this.stateNavigationService.navigateToState(this.navItemsPlanManagementLookups[0].route);
    } else if (this.hasPermissionRequirement) {
      this.stateNavigationService.navigateToState(this.navItemsRequirementsLookups[0].route);
    } else if (this.hasPermissionSpace) {
      this.stateNavigationService.navigateToState(this.navItemsSpaceManagementLookups[0].route);
    } else if (this.hasPermissionSections) {
      this.stateNavigationService.navigateToState(this.navItemsSectionsLookups[0].route);
    }
  }
}
