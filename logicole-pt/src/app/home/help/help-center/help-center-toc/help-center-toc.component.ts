import {Component, EventEmitter, Input, OnDestroy, Output, ViewChild} from '@angular/core';
import {HelpCenterService} from '../help-center.service';
import {ITreeState, TreeComponent, TreeNode} from '@circlon/angular-tree-component';
import {LoggerService} from '@lc-logger-service';
import {HelpToc} from '../../models/help-toc.model';
import {Subject} from 'rxjs';
import {TocNode} from '../../models/toc-node.model';
import {takeUntil} from 'rxjs/operators';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {Release} from '../../models/release.model';
import {HelpUtil} from '../../models/help-util';
import {DisplayMode} from '../../models/display-mode.enum';

@Component({
  selector: 'lc-help-center-toc',
  templateUrl: './help-center-toc.component.html'
})
export class HelpCenterTocComponent implements OnDestroy {

  public tocNodes: TocNode[];
  public isTreeLoading: boolean = false;
  public state: ITreeState;

  private _toc: HelpToc;
  private _userOrgIds: Array<string> = [];
  private activeNode: TreeNode;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public release: Release = HelpUtil.currentRelease;
  @Input() public displayMode: DisplayMode = DisplayMode.BEST_PUB;
  @Input() public viewAll: boolean = false;
  @Input() public ht: number;

  @Output()
  public selectedNodeChanged: EventEmitter<TreeNode> = new EventEmitter<TreeNode>();

  @ViewChild('tree') public tree: TreeComponent;

  constructor(private logger: LoggerService,
              public helpCenterService: HelpCenterService) {

    this.helpCenterService.revisitContent$.pipe(takeUntil(this.destroy$)).subscribe((helpLink) => {
      this.selectNodeForContent((helpLink) ? helpLink.helpAssetFormat : null);
    });
  }

  /*
    Reference:
    https://angular2-tree.readme.io/docs
  */
  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  public set toc(toc: HelpToc) {
    this._toc = toc;
    this.configureToc();
    if (this._toc) {
      this.isTreeLoading = false;
      this.tocNodes = this._toc.rootNodes;
      if (this.tree && this.tree.treeModel) {
        this.tree.treeModel.update();
      }
    } else {
      this.logger.warn('set toc called with invalid parameter.');
    }
    // Clear any previously selected nodes.
    this.activateNode(null);
  }

  @Input()
  set userOrgIds(userOrgIds: Array<string>) {
    this._userOrgIds = userOrgIds;
    this.configureToc();
  }

  private configureToc() {
    // TODO Revisit.  Do we need to factor in the value of this.release and this.displayMode? e.g. Remove nodes that have no value for the set release.
    if (this._toc && !this.viewAll) {
      this._toc.configureForUserOrg((this._userOrgIds) ? this._userOrgIds : []);
    }
  }

  private selectNodeForContent(helpAssetFormat: HelpAssetFormat) {
    if (helpAssetFormat) {
      let tgtNodeData = null;
      for (let i = 0; i < this.tree.treeModel.nodes.length; i++) {
        tgtNodeData = this.getNodeForContent(this.tree.treeModel.nodes[i], helpAssetFormat);
        if (tgtNodeData) {
          this.activateNode(tgtNodeData);
          return;
        }
      }
    }
  }

  private getNodeForContent(tocNode: TocNode, helpAssetFormat: HelpAssetFormat): TocNode {
    if ((tocNode.assetId === helpAssetFormat.assetId) && (tocNode.formatType === helpAssetFormat.formatType)) {
      return tocNode;
    }
    if (tocNode.children) {
      let tgtNode = null;
      for (let i = 0; i < tocNode.children.length; i++) {
        tgtNode = this.getNodeForContent(tocNode.children[i], helpAssetFormat);
        if (tgtNode) {
          return tgtNode;
        }
      }
    }
    return null;
  }

  private activateNode(nodeData: TocNode) {
    const activeNodeIds = {};
    if (nodeData) {
      activeNodeIds[nodeData.id] = true;
    }

    this.state = {
      ...this.state,
      activeNodeIds
    };
  }

  public onEvent($event) {
    if ($event && ($event.eventName === 'activate')) {
      this.activeNode = $event.node;
      this.selectedNodeChanged.emit($event.node);
    } else if ($event && ($event.eventName === 'deactivate')) {
      const activeNodes = $event.treeModel.getActiveNodes();
      if ((!activeNodes || (activeNodes.length === 0)) && this.activeNode) {
        // Keep the selected node selected unless another node is selected
        this.activeNode.toggleActivated();
      }
    }
  }
}
