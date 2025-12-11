import {Component, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';

@Component({
  selector: 'lc-inv-audit-completed-info',
  templateUrl: './inv-audit-completed-info.component.html',
  styles: []
})
export class InvAuditCompletedInfoComponent implements OnInit {

  public collapseAuditCompletedIsOpen: boolean = false;

  constructor(public invAuditsService: InvAuditsService) {
  }

  public ngOnInit() {
  }
}
