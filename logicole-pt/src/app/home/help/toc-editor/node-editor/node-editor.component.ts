import {AfterViewChecked, Component, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {LcTextInputComponent} from '@lc-common-components';
import {HelpToc} from '../../models/help-toc.model';
import {TreeNode} from '@circlon/angular-tree-component';
import {TreeEvent} from '../../models/tree-event.model';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';

@Component({
  selector: 'lc-node-editor',
  templateUrl: './node-editor.component.html'
})
export class NodeEditorComponent implements AfterViewChecked {

  @Input() public tocVer: HelpToc;
  @Input() public tocHelpAssetFormat: HelpAssetFormat;
  public currentNode: TreeNode;
  private dataChanged: boolean;

  @Output()
  public nodeChanged: EventEmitter<TreeEvent> = new EventEmitter<TreeEvent>();

  @ViewChild('nodeNameComponent') public nameInput: LcTextInputComponent;

  public helpContentStatus = HelpContentStatus;

  constructor(public helpCenterService: HelpCenterService) { }

  @Input()
  public set node(n: TreeNode) {
    this.currentNode = n;
    this.dataChanged = false;
  }

  public ngAfterViewChecked() {
    if (this.nameInput) {
      this.nameInput.registerOnTouched(() => {
        this.nodeNameLostFocus();
      });
    }
  }

  public isEditable(): boolean {
    return (this.tocVer && this.tocHelpAssetFormat && (this.tocHelpAssetFormat.status === this.helpContentStatus.DEVELOPMENT) && this.helpCenterService.canEditContent);
  }

  public nodeNameLostFocus() {
    if (this.dataChanged) {
      this.emitEvent(null);
    }
  }

  public nodeNameChanged() {
    this.dataChanged = true;
    if (this.currentNode && this.currentNode.treeModel) {
      this.currentNode.treeModel.update();
    }
  }

  public addChild() {
    if (this.currentNode) {
      const newNode = this.tocVer.addNode(this.currentNode.treeModel, this.currentNode.data.id);
      this.emitEvent(newNode.id);
    }
  }

  public removeNode() {
    if (this.currentNode) {
      this.tocVer.removeNode(this.currentNode.treeModel, this.currentNode.data.parentId, this.currentNode.data.id);
      this.emitEvent(this.currentNode.data.parentId);
    }
  }

  public addSibling() {
    if (this.currentNode) {
      const newNode = this.tocVer.addNode(this.currentNode.treeModel, this.currentNode.data.parentId);
      this.emitEvent(newNode.id);
    }
  }

  public moveUp() {
    if (this.currentNode) {
      this.tocVer.moveNode(this.currentNode.treeModel, this.currentNode.data.parentId, this.currentNode.data.id, -1);
      this.emitEvent(null);
    }
  }

  public moveDown() {
    if (this.currentNode) {
      this.tocVer.moveNode(this.currentNode.treeModel, this.currentNode.data.parentId, this.currentNode.data.id, 1);
      this.emitEvent(null);
    }
  }

  private emitEvent(activateNodeId: number) {
    this.nodeChanged.emit(new TreeEvent(this.currentNode.treeModel, activateNodeId));
  }

}
