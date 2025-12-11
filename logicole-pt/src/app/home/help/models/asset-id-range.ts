
export class AssetIdRange {

  private startAssetId: number;
  private endAssetId: number;

  constructor(lowAssetId: string, highAssetId: string) {
    this.startAssetId = Number(lowAssetId);
    this.endAssetId = Number(highAssetId);
  }

  public contains(assetId: string): boolean {
    const assetIdNum: number = Number(assetId);
    return ((assetIdNum >= this.startAssetId) && (assetIdNum <= this.endAssetId));
  }

}
