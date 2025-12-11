import {ChangeDetectionStrategy, Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LoggerService} from '@lc-logger-service';

@Component({
  selector: 'lc-apply-all-link',
  templateUrl: './lc-apply-all-link.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class LcApplyAllLinkComponent implements OnInit {

  @Input()
  public applyAllLinkId: string;
  @Input()
  public ariaLabel: string;
  @Input()
  public currentValue: any;
  @Input()
  public originalValue: any;
  @Input()
  public show: boolean;
  @Output()
  public applyClicked: EventEmitter<any> = new EventEmitter<any>();

  constructor(private logger: LoggerService) {
  }

  public ngOnInit(): void {
    this.validateRequiredInputs();
  }

  public onApplyClicked(event: MouseEvent): void {
    event.preventDefault();
    this.applyClicked.emit(this.currentValue);
  }

  private validateRequiredInputs(): void {
    if (!this.applyAllLinkId) {
      this.logger.warn(`applyAllLinkId in ${LcApplyAllLinkComponent.name} not defined`);
    }
    if (!this.ariaLabel) {
      this.logger.warn(`ariaLabel in ${LcApplyAllLinkComponent.name} not defined`);
    }
  }
}
