import {TocNode} from './toc-node.model';
import {TreeModel} from '@circlon/angular-tree-component';
import {HelpUtil} from './help-util';
import {HelpAssetFormat} from './help-asset-format.model';
import {HelpAsset} from './help-asset.model';

export class HelpToc {
  public rootNodes: TocNode[];

  public helpAssetFormat: HelpAssetFormat;
  public dfltAssetId: string;
  public dfltFormat: string;
  public nextNodeId: number;

  constructor(jsonStr: string, helpAsset: HelpAsset, helpAssetFormat: HelpAssetFormat, status?: string) {
    this.helpAssetFormat = helpAssetFormat;

    try {
      this.setRootNodes(HelpUtil.parseJSONStr(jsonStr));
    } catch (err) {
      this.rootNodes = [];
    }
  }

  private setRootNodes(objList: any[]) {
    this.rootNodes = [];
    for (let i = 0; i < objList.length; i++) {
      const node: TocNode = new TocNode(objList[i]);
      if (node.name) {
        this.rootNodes.push(node);
      } else {
        this.dfltAssetId = node.dfltAssetId;
        this.dfltFormat = node.formatType;
      }
    }

    this.nextNodeId = 1;
    for (let i = 0; i < this.rootNodes.length; i++) {
      this.assignNodeIds(this.rootNodes[i], null);
    }
  }

  private assignNodeIds(node: TocNode, parentId: number) {
    node.id = this.nextNodeId++;
    node.parentId = parentId;
    if (node.children) {
      for (let i = 0; i < node.children.length; i++) {
        this.assignNodeIds(node.children[i], node.id);
      }
    }
  }

  public configureForUserOrg(ancestryOrgIds: Array<string>) {
    for (let i = 0; i < this.rootNodes.length; i++) {
      this.suppressOrgSpecificNodes(this.rootNodes[i], ancestryOrgIds);
    }
  }

  private suppressOrgSpecificNodes(node: TocNode, ancestryOrgIds: Array<string>): boolean {
    let allChildrenSuppressed = true;
    if (node.children) {
      for (let i = 0; i < node.children.length; i++) {
        const childSuppressed = this.suppressOrgSpecificNodes(node.children[i], ancestryOrgIds);
        if (!childSuppressed) {
          allChildrenSuppressed = false;
        }
      }
    }

    const nodeHasChildren = node.children && (node.children.length > 0);

    if (nodeHasChildren && allChildrenSuppressed && !node.assetId) {
      // The node has no data and no children to display so suppress it.
      node.suppressed = true;
    } else if (nodeHasChildren && !allChildrenSuppressed) {
      node.suppressed = false;
    } else {
      this.setNodeSuppressionForUser(node, ancestryOrgIds);
    }

    return node.suppressed;
  }

  private setNodeSuppressionForUser(node: TocNode, ancestryOrgIds: Array<string>) {
    if (!node.appliesToOrgIds || node.appliesToOrgIds.length === 0) {
      node.suppressed = false;
    } else {
      // The node is suppressed unless we find the user's org in the appliesToOrgIds array.
      node.suppressed = !HelpUtil.isUserInOrgs(node.appliesToOrgIds, ancestryOrgIds);
    }
  }

  public getJSONStr(): string {
    const data = [];
    data.push({dfltAssetId: this.dfltAssetId});
    for (let i = 0; i < this.rootNodes.length; i++) {
      data.push(this.rootNodes[i]);
    }
    return JSON.stringify(data, (key, val) => {
      if ((key !== 'id') && (key !== 'parentId') && (key !== 'suppress')) {
        return val;
      }
    }, 4);
  }

  public getNewNode(parentId: number): TocNode {
    return new TocNode({ name: 'New Node', id: this.nextNodeId++, parentId: parentId});
  }

  public addNode(treeModel: TreeModel, parentNodeId: number): TocNode {
    const newNode = this.getNewNode(parentNodeId);
    let siblings = this.rootNodes;
    if (parentNodeId) {
      const parentNode = treeModel.getNodeById(parentNodeId).data;
      if (parentNode) {
        if (!parentNode.children) {
          parentNode.children = [];
        }
        siblings = parentNode.children;
      }
    }

    siblings.push(newNode);
    return newNode;
  }


  public removeNode(treeModel: TreeModel, parentNodeId: number, nodeId: number) {
    const nodes = (parentNodeId) ? treeModel.getNodeById(parentNodeId).data.children : this.rootNodes;
    if (nodes) {
      for (let i = 0; i < nodes.length; i++) {
        if (nodes[i].id === nodeId) {
          nodes.splice(i, 1);
          return;
        }
      }
    }
  }

  public moveNode(treeModel: TreeModel, parentNodeId: number, nodeId: number, dir: number) {
    const nodes = (parentNodeId) ? treeModel.getNodeById(parentNodeId).data.children : this.rootNodes;
    for (let i = 0; i < nodes.length; i++) {
      if (nodes[i].id === nodeId) {
        const oldIdx = i;
        const newIdx = oldIdx + dir;
        if ((newIdx >= 0) && (newIdx < nodes.length)) {
          const moveNode = nodes[oldIdx];
          nodes.splice(oldIdx, 1);
          nodes.splice(newIdx, 0, moveNode);
        }
        return;
      }
    }
  }
}
