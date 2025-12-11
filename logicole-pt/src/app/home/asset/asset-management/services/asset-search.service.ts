import {Injectable} from '@angular/core';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {ElementConstants} from '@lc-constants/*';
import {LcSearchFiltersComponent, LcStatusFilterComponent, LcYesNoFilterComponent} from '@lc-common-components';

@Injectable()
export class AssetSearchService {

  public searchOptionsCollapsed: boolean = false;
  public searchInput: string = '';
  public searchButtonClicked: boolean = false;
  public isSearchLoading: boolean = false;
  public isMultiSelectEnabled: boolean;
  public isAllSelected: boolean;
  public addButtonElement: string = ElementConstants.ASSET_MANAGEMENT_CREATE_RPE;

  public statusFilterComponent: LcStatusFilterComponent;

  public searchFiltersComponent: LcSearchFiltersComponent;

  public isMaintenancePerformedOnParentAssetFilter: LcYesNoFilterComponent;

  public isConditionAssessmentRequiredFilter: LcYesNoFilterComponent;

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Assembly Category',
        aggregationIdentifier: 'assemblyCategory',
        elasticSearchFieldName: 'assemblyCategory',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Assessment Required',
        aggregationIdentifier: 'isAssessmentRequired',
        elasticSearchFieldName: 'IsAssessmentRequired',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Capacity Unit',
        aggregationIdentifier: 'capacityUnit',
        elasticSearchFieldName: 'capacityUnit',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Capacity Value',
        aggregationIdentifier: 'capacityValue',
        elasticSearchFieldName: 'capacityValue',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Number',
        aggregationIdentifier: 'facilityNumber',
        elasticSearchFieldName: 'facilityNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Subsystem',
        aggregationIdentifier: 'facilitySubsystem',
        elasticSearchFieldName: 'facilitySubsystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility System',
        aggregationIdentifier: 'facilitySystem',
        elasticSearchFieldName: 'facilitySystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Hazards',
        aggregationIdentifier: 'hazards',
        elasticSearchFieldName: 'hazards',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Life Expectancy (Years)',
        aggregationIdentifier: 'lifeExpectancyInYears',
        elasticSearchFieldName: 'lifeExpectancyInYears',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Maintenance Schedule Required',
        aggregationIdentifier: 'isMaintenanceScheduleRequired',
        elasticSearchFieldName: 'isMaintenanceScheduleRequired',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Nomenclature',
        aggregationIdentifier: 'nomenclature',
        elasticSearchFieldName: 'nomenclature',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Other location',
        aggregationIdentifier: 'otherLocation',
        elasticSearchFieldName: 'otherLocation',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Quality Assurance Inspection Method',
        aggregationIdentifier: 'qaInspectionMethod',
        elasticSearchFieldName: 'qaInspectionMethod',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Quality Control Inspection Method',
        aggregationIdentifier: 'qcInspectionMethod',
        elasticSearchFieldName: 'qcInspectionMethod',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Risk Factor',
        aggregationIdentifier: 'riskFactor',
        elasticSearchFieldName: 'riskFactor',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Room Number',
        aggregationIdentifier: 'roomNumber',
        elasticSearchFieldName: 'roomNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Service Status',
        aggregationIdentifier: 'serviceStatus',
        elasticSearchFieldName: 'serviceStatus',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Specification Unit',
        aggregationIdentifier: 'specificationUnit',
        elasticSearchFieldName: 'specificationUnit',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Specification Value',
        aggregationIdentifier: 'specificationValue',
        elasticSearchFieldName: 'specificationValue',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Tags',
        aggregationIdentifier: 'tags',
        elasticSearchFieldName: 'tags',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public aggregations = [];

  constructor() {}


}
