import { Injectable } from '@angular/core';
import {HelpDisplayHistory} from '../models/help-display-history.model';
import {HelpCenterService} from './help-center.service';
import {HelpLink} from '../models/help-link.model';

@Injectable({
  providedIn: 'root'
})
export class HelpHistoryService {

  private viewHistory: HelpDisplayHistory;
  private currentHistoryIdx: number;

  constructor(private helpCenterService: HelpCenterService) { }

  public addToHistory(helpLink: HelpLink) {
    if (!this.viewHistory) {
      this.viewHistory = new HelpDisplayHistory();
    }
    this.viewHistory.add(helpLink);
    this.setHistoryNavVars();
  }

  public goBack() {
    this.helpCenterService.revisitContent(this.viewHistory.goBack());
    this.setHistoryNavVars();
  }

  public goForward() {
    this.helpCenterService.revisitContent(this.viewHistory.goForward());
    this.setHistoryNavVars();
  }

  private setHistoryNavVars() {
    this.helpCenterService.canGoBack = this.viewHistory.canGoBack();
    this.helpCenterService.canGoForward = this.viewHistory.canGoForward();
  }

}
