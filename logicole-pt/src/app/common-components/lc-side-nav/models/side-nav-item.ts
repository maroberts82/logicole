import {RouteInfo} from '../../../constants';

export class SideNavItem {
  public text?: string;
  public collapsed?: boolean;
  public items?: SideNavItem[];
  public route?: RouteInfo;
  public seleniumId?: string;
  public isHeading?: boolean = false;
  public headingLevel?: number;

  constructor(obj?: any) {
    this.text = obj && obj.text;
    this.collapsed = obj && obj.collapsed;
    this.items = obj && obj.items;
    this.route = obj && obj.route;
    this.seleniumId = obj && obj.id;
    this.isHeading = obj?.isHeading || false;
    this.headingLevel = obj?.headingLevel || null;
  }
}
