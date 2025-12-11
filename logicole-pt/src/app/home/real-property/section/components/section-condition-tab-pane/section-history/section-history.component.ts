import {Component, OnInit} from '@angular/core';
import {SectionService} from '../../../../services/section.service';
import {UtilService} from '../../../../../../services/util.service';
import {LoggerService} from '@lc-logger-service';

@Component({
  selector: 'lc-section-history',
  templateUrl: './section-history.component.html',
  styles: []
})
export class SectionHistoryComponent implements OnInit {

  public collapsed: boolean = false;

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              public sectionService: SectionService) {
  }

  public ngOnInit() {
    this.logger.debug(`ngOnInit() this.sectionService.selectedSection.historicalSectionConditionList: ${JSON.stringify(this.sectionService.selectedSection.historicalSectionConditionList)}`);
  }

}
