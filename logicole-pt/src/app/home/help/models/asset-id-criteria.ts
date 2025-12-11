import {AssetIdRange} from './asset-id-range';

export class AssetIdCriteria {

  private assetIdList: string[] = [];
  private assetIdRanges: AssetIdRange[] = [];

  constructor(arr: string[]) {
    const singleRegex = new RegExp('^\\d{4}$');
    const rangeRegex = new RegExp('(\\d{4})\\s*-\\s*(\\d{4})');

    for (const item of arr) {
      if (item.match(singleRegex)) {
        this.assetIdList.push(item);
      } else {
        const match = item.match(rangeRegex);
        if (match) {
          this.assetIdRanges.push(new AssetIdRange(match[1], match[2]));
        }
      }
    }
  }

  public meetsCriteria(assetId: string) {
    for (const item of this.assetIdList) {
      if (item === assetId) {
        return true;
      }
    }
    for (const rng of this.assetIdRanges) {
      if (rng.contains(assetId)) {
        return true;
      }
    }
    return false;
  }

}
