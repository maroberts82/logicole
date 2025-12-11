import {Component, Input, OnInit} from '@angular/core';
import {RouteInfo} from '@lc-constants/*';
import {StateNavigationService} from '@lc-services/*';

@Component({
  selector: 'lc-number-card',
  templateUrl: './lc-number-card.component.html'
})
export class LcNumberCardComponent implements OnInit {

  constructor(private navigationService: StateNavigationService) { }

  @Input() public count: number;
  @Input() public id: string;
  @Input() public name: string;
  @Input() public route: RouteInfo;

  public ngOnInit() {}

  public isActionable(newClass: string, count: number) {
    let useClass: string = 'text-dark';
    if (count > 0) {
      useClass = newClass;
    }
    return useClass;
  }

  public goTo() {
    return this.navigationService.navigateTo(this.route);
  }

}
