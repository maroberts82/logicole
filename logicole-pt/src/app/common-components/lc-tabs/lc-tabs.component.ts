import {AfterContentInit, AfterViewChecked, Component, ContentChild, ContentChildren, EventEmitter, Input, Output, QueryList} from '@angular/core';
import {LcTabComponent} from './lc-tab/lc-tab.component';
import {LcTabFooterComponent} from './lc-tab-footer/lc-tab-footer.component';

@Component({
  selector: 'lc-tabs',
  templateUrl: './lc-tabs.component.html'
})
export class LcTabsComponent implements AfterContentInit {

  @Input()
  public activeTab: string;
  @Output()
  public activeTabChanged: EventEmitter<string> = new EventEmitter<string>();

  @ContentChildren(LcTabComponent)
  public tabComponentQueryList: QueryList<LcTabComponent>;
  @ContentChild(LcTabFooterComponent)
  public tabFooterComponent: LcTabFooterComponent;

  public previousTab: string;

  constructor() {
  }

  public ngAfterContentInit() {
    if (!this.activeTab) {
      this.activeTab = this.tabComponentQueryList.first.tabId;
    }
  }

  public onTabClicked(selectedTabId: string) {
    this.activeTab = selectedTabId;
    if (this.activeTab !== this.previousTab){
      this.previousTab = this.activeTab;
      this.activeTabChanged.emit(this.activeTab);
    }
  }
}
