import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-abi-staging-workflow-graph',
  templateUrl: './abi-staging-workflow-graph.component.html'
})
export class AbiStagingWorkflowGraphComponent implements OnInit {

  @Input()
  public wfStatus: string;
  public statusList: Array<string> = [];
  public progressBarNodeStyle: any = null;

  constructor() {
  }

  public ngOnInit(): void {
    this.statusList.push('Incomplete');
    this.statusList.push('Merging');
    this.statusList.push('Pending Approval');
    this.statusList.push('Approved');
    this.statusList.push('Published');
    this.progressBarNodeStyle = {'width': (100 / this.statusList.length) + '%'};
  }

  public getNodeClass(workflowNodeStatus: string): string {
    const currentStatusIndex = this.statusList.findIndex(value => value.replace(' ', '') === workflowNodeStatus.replace(' ', ''));
    const activeStatusIndex = this.statusList.findIndex(value => value.replace(' ', '') === this.wfStatus);
    const isActive: boolean = this.isSpecifiedStatusActive(workflowNodeStatus);
    return isActive || activeStatusIndex > currentStatusIndex ? 'active' : '';
  }

  public getStatusClass(workflowNodeStatus: string): string {
    const currentStatusIndex = this.statusList.findIndex(value => value.replace(' ', '') === workflowNodeStatus.replace(' ', ''));
    const activeStatusIndex = this.statusList.findIndex(value => value.replace(' ', '') === this.wfStatus);
    const isActive: boolean = this.isSpecifiedStatusActive(workflowNodeStatus);
    if (isActive) {
      return 'active fas fa-map-marker';
    } else if (activeStatusIndex > currentStatusIndex) {
      return 'active fas fa-circle';
    } else {
      return 'far fa-circle';
    }
  }

  private isSpecifiedStatusActive(workflowNodeStatus: string): boolean {
    let isActive: boolean = this.compareStatus(workflowNodeStatus, this.wfStatus);
    if (!isActive && (workflowNodeStatus === 'Incomplete')) {
      isActive = this.checkForOtherIncompleteStatuses(this.wfStatus);
    }
    return isActive;
  }

  private compareStatus(leftStatus: string, rightStatus: string): boolean {
    let areEqual: boolean;
    let left = leftStatus;
    if ((left !== null) && (left !== undefined)) {
      left = left.toLowerCase().replace(' ', '');
    }
    let right = rightStatus;
    if ((right !== null) && (right !== undefined)) {
      right = right.toLowerCase().replace(' ', '');
    }
    areEqual = (left === right);
    return areEqual;
  }

  private checkForOtherIncompleteStatuses(nonMatchingStatus: string): boolean {
    let areEqual: boolean = false;
    switch (nonMatchingStatus.toLowerCase()) {
      case 'unverified':
      case 'verified':
      case 'merged':
        areEqual = true;
        break;
      default:
        break;
    }
    return areEqual;
  }

}
