import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {Configuration} from '@lc-app-models';

@Component({
  selector: 'lc-add-update-configuration',
  templateUrl: './add-update-configuration.component.html',
  styles: []
})
export class AddUpdateConfigurationComponent implements OnInit {


  @Input() public selectedConfiguration: Configuration;

  @Input() public title: string;


  @Output() public submitClicked = new EventEmitter();

  @Output() public cancelClicked = new EventEmitter();


  constructor() { }

  public ngOnInit() {
  }


  public submit(): void {
    this.submitClicked.emit(this.selectedConfiguration);
  }


  public cancel() {
    this.selectedConfiguration = new Configuration();
    this.cancelClicked.emit();
  }
}
