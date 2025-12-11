import {Metadata} from '../../../models/metadata.model';

export class Release {
  public id: string;
  public index: number;
  public name: string;
  public repoName: string;
  public dirName: string;
  public isCurrent: boolean;
  public _metadata: Metadata;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.index = obj && obj.index || 0;
    this.name = obj && obj.name || 'No name';
    this.repoName = obj && obj.repoName || 'No repo name';
    this.dirName = obj && obj.dirName || '';
    this.isCurrent = obj && obj.isCurrent || false;
    this._metadata = new Metadata((obj) ? obj._metadata : null);
  }

  public matches(relStr: string): boolean {
    return ((this.name === relStr) || (this.repoName === relStr) || (this.dirName === relStr));
  }

  public matchesRelease(release: Release): boolean {
    return (this.index === release.index);
  }

  public toString() {
    return this.name;
  }
}
