package com.dsu.dsu_query;

public class Helper {
    public static boolean after_removal_is_connected(int[][] adjList,int nodes,int a,int b,boolean vis[])
    {
        boolean flag=false;
        vis[a]=true;
        for(int i=1;i<=nodes;i++)
        {
            if(adjList[a][i]==1 && !vis[i])
            {
                if(i==b)
                {
                    flag=true;
                    break;
                }
                flag=after_removal_is_connected(adjList,nodes,i,b,vis);
                if(flag)
                    break;
            }
        }
        return flag;
    }
    static int cnt;
    public static void dfs(int[][] adjList,int nodes,int r,boolean[] vis)
    {
        cnt++;
        vis[r]=true;

        for(int i=1;i<=nodes;i++)
        {
            if(adjList[r][i]==1 && !vis[i])
            {
                dfs(adjList,nodes,i,vis);
            }
        }
        // System.out.println(cnt);
    }
    public static int connected_components(int[][] adjList,int nodes,int r)
    {
        cnt=0;
        boolean[] vis=new boolean[nodes+1];
        dfs(adjList,nodes,r,vis);
        return cnt;
    }

    public static void initialize_new_parent(int[][] adjList,int[] new_parent,int nodes,int row,int a,boolean[] vis)
    {
        new_parent[row]=a;
        vis[row]=true;

        for(int i=1;i<=nodes;i++)
        {
            if(adjList[row][i]==1 && !vis[i])
            {
                initialize_new_parent(adjList, new_parent, nodes, i, a, vis);
            }
        }
    }
}
