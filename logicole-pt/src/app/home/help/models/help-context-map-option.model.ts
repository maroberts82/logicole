import {HelpContextMap} from './help-context-map.model';

export class HelpContextMapOption {
  public text: string;
  public value: string;
  public id: string;
  public sortBy: number;
  public status: string;

  constructor(helpContextMap: HelpContextMap, modifiedDateTimeStr) {
    this.text = helpContextMap.status + ', ' + modifiedDateTimeStr;
    this.value = helpContextMap.id;
    this.id = helpContextMap.id;
    this.status = helpContextMap.status;
    this.sortBy = (helpContextMap._metadata.modifiedDate) ? new Date(helpContextMap._metadata.modifiedDate).getTime() : 0;
  }
}
