import {HelpLink} from './help-link.model';

export class HelpDisplayHistory {
  public history: HelpLink[];
  public currentIdx: number;

  constructor(obj?: any) {
    this.history = [];
    this.currentIdx = -1;
  }

  public add(helpLink: HelpLink) {
    if (this.currentIdx < (this.history.length - 1)) {
      // Adding content negates the previous forward path.
      // Truncate the history beyond the current index.
      this.history.splice(this.currentIdx + 1);
    }
    this.history.push(helpLink);
    this.currentIdx = this.history.length - 1;
  }

  public goBack(): HelpLink {
    return this.goToHistoryIdx((this.canGoBack()) ? this.currentIdx - 1 : this.currentIdx);
  }

  public goForward(): HelpLink {
    return this.goToHistoryIdx((this.canGoForward()) ? this.currentIdx + 1 : this.currentIdx);
  }

  private goToHistoryIdx(idx: number): HelpLink {
    if (this.currentIdx !== idx) {
      this.currentIdx = idx;
      return this.history[this.currentIdx];
    }
  }

  public canGoBack(): boolean {
    return (this.currentIdx > 0);
  }

  public canGoForward() {
    return (this.history && (this.currentIdx < (this.history.length - 1)));
  }

}
