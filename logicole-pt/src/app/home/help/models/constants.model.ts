export class Constants {
  public static ANY_ORG: string = 'ANY';
  public static ANY_ROLE: string = 'ANY';

  public static ANY_ORG_TXT: string = 'Any Organization';
  public static ANY_ROLE_TXT: string = 'Any Role';

  public static ANY_STATUS: number = 0;
  public static PUB_OR_DEV: number = 1;
  public static PUB_ONLY: number = 2;

  public static MAP_EVENT_MAP_UPDATED = 1;
  public static MAP_EVENT_CONTENT_ADDED = 2;
  public static MAP_EVENT_CONTENT_REMOVED = 3;

  public static CATEGORY_OVERVIEW: string = 'Overview';
  public static CATEGORY_TNG_GUIDE: string = 'Training Guide';
  public static CATEGORY_WF: string = 'Workflow';
  public static CATEGORY_SXS: string = 'Step-by-Step';
  public static CATEGORY_VIDEO: string = 'Video';
  public static CATEGORY_XW: string = 'DMLSS-LogiCole Crosswalk';
  public static CATEGORY_CW: string = 'eLearning';
  public static CATEGORY_EXTERNAL_TNG: string = 'External Training';
  public static CATEGORY_REFERENCE: string = 'Reference Material';
  public static CATEGORY_INFOGRAPHIC: string = 'Infographic';
  public static CATEGORY_PE: string = 'Practical Exercise';

  public static stdCategoryOptions: string[] = [
    Constants.CATEGORY_OVERVIEW,
    Constants.CATEGORY_TNG_GUIDE,
    Constants.CATEGORY_WF,
    Constants.CATEGORY_SXS,
    Constants.CATEGORY_VIDEO,
    Constants.CATEGORY_PE,
    Constants.CATEGORY_CW,
    Constants.CATEGORY_EXTERNAL_TNG,
    Constants.CATEGORY_REFERENCE,
    Constants.CATEGORY_INFOGRAPHIC
   ];

  public static PRINT_NONE: string = 'NONE';
}
