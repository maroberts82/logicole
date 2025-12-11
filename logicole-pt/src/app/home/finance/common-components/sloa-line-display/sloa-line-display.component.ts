import {Component, Input, OnInit} from '@angular/core';
import {SLOA} from '../../models/SLOA.model';

@Component({
  selector: 'lc-sloa-line-display',
  templateUrl: './sloa-line-display.component.html',
  styleUrls: ['sloa-line-display.component.scss']
})
export class SloaLineDisplayComponent implements OnInit {
  @Input() public sloa: SLOA;
  @Input() public startFiscalYear: string;
  @Input() public endFiscalYear: string;
  @Input() public icon: string;
  public readonly MAIN_ACCOUNT_CODE: string = 'Main Account Code';
  public readonly SUB_ACCOUNT: string = 'Sub Account';
  public readonly DEPARTMENT_REGULAR_CODE: string = 'Department Regular Code';
  public readonly STARTING_FISCAL_YEAR: string = 'Starting Fiscal Year';
  public readonly ENDING_FISCAL_YEAR: string = 'Ending Fiscal Year';
  public readonly AVAILABILITY_TYPE_CODE: string = 'Availability Type Code';
  public readonly REIMBURSABLE_CODE: string = 'Reimbursable Code';
  public readonly BUDGET_LINE_ITEM_IDENTIFIER: string = 'Budget Line Item Identifier';
  public readonly SUB_ALLOCATION_HOLDER: string = 'Sub Allocation Holder';
  public readonly AGENCY_DISBURSING_IDENTIFIER: string = 'Agency Disbursing Identifier';
  public readonly AGENCY_ACCOUNTING_IDENTIFIER: string = 'Agency Accounting Identifier';
  public readonly FUNDING_CENTER: string = 'Funding Center';
  public readonly PROJECT_WBS: string = 'Project (WBS)';
  public readonly ACTIVITY_IDENTIFIER: string = 'Activity Identifier';
  public readonly FUNCTIONAL_AREA: string = 'Functional Area';
  public readonly FUND_CODE: string = 'Fund Code';

  constructor() { }

  public ngOnInit() {
  }

}
