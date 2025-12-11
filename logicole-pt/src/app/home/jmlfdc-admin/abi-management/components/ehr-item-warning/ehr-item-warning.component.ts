import {ChangeDetectionStrategy, Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-ehr-item-warning',
  templateUrl: './ehr-item-warning.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class EhrItemWarningComponent implements OnInit {

  @Input()
  public isEhrItem: boolean = false;

  constructor() {
  }

  public ngOnInit(): void {
  }


}
