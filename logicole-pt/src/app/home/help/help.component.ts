import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';

@Component({
  selector: 'lc-help-property',
  templateUrl: './help.component.html'
})
export class HelpComponent implements OnInit {

  constructor(private logger: LoggerService) {
  }

  public ngOnInit() {
  }

}
