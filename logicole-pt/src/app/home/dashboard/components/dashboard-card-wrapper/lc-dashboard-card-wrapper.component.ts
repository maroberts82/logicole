import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-dashboard-card-wrapper',
  templateUrl: './lc-dashboard-card-wrapper.component.html',
  styleUrls: ['./lc-dashboard-card-wrapper.component.scss']
})
export class LcDashboardCardWrapperComponent implements OnInit {

  @Input() public cardId: string;
  @Input() public cardName: string;
  @Input() public flipCardToolTip: string;
  @Input() public flipCardToolTipFlipped: string;
  @Input() public isLoading: boolean;
  @Input() public isFlipCard: boolean;

  @Output() public goToButtonClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public refreshButtonClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public cardFlipped: EventEmitter<boolean> = new EventEmitter<boolean>();

  public isFlipped: boolean = false;
  public isIE: boolean = false;

  constructor(private utilService: UtilService) { }

  public ngOnInit() {
    const versionIE = this.utilService.detectIE();
    this.isIE = (versionIE > 0 && versionIE < 12);
  }

  public onFlipClick(){
    this.isFlipped = !this.isFlipped;
    this.cardFlipped.emit(this.isFlipped);
  }

  public goToClick(): void {
    this.goToButtonClicked.emit();
  }

  public onRefreshClick(): void {
    this.refreshButtonClicked.emit();
  }

}
