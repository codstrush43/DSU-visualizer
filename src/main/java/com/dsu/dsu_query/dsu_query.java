package com.dsu.dsu_query;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.RequestMapping;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.*;
import java.util.function.BiFunction;

@RestController
@RequestMapping("/DSU")
public class dsu_query {
    
    private static final Map<String,Object> map=new HashMap<>();
    static int[] parent;
    static int[] union;
    static int[][] adjList;
    static int nodes;

    private static int find_ultimate_parent(int v)
    {

        if(parent[v]==v)
        {
            return v;
        }
        return parent[v]=find_ultimate_parent(parent[v]);
    }

    
    static
    {
        map.put("init",(Consumer<Integer>)(n)->{
            parent=new int[n+1];
            union=new int[n+1];
            adjList=new int[n+1][n+1];
            nodes=n;
            for(int i=1;i<=n;i++)
            {
                parent[i]=i;
                union[i]=1;
            }
            
        });
        map.put("connect",(BiConsumer<Integer,Integer>)(a,b)->{
             int ultimate_parent_a=find_ultimate_parent(a);
             int ultimate_parent_b=find_ultimate_parent(b);
             int union_ultimate_parent_a=union[ultimate_parent_a];
             int union_ultimate_parent_b=union[ultimate_parent_b];
             adjList[a][b]=1;
             adjList[b][a]=1;

             if(union_ultimate_parent_a==union_ultimate_parent_b)
             {
                parent[ultimate_parent_b]=ultimate_parent_a;
                union[ultimate_parent_a]+=union[ultimate_parent_b];
             }
             else if(union_ultimate_parent_a>union_ultimate_parent_b)
             {
                parent[ultimate_parent_b]=ultimate_parent_a;
                union[ultimate_parent_a]+=union[ultimate_parent_b];
             }
             else
             {
                parent[ultimate_parent_a]=ultimate_parent_b;
                union[ultimate_parent_b]+=union[ultimate_parent_a];
             }
        }); 

        map.put("isConnected",(BiFunction<Integer,Integer,Boolean>)(a,b)->{
            int ultimate_parent_a=find_ultimate_parent(a);
            int ultimate_parent_b=find_ultimate_parent(b);

            if(ultimate_parent_a==ultimate_parent_b) 
            {
                return true;
            }
            return false;
        });

        map.put("Disconnect",(BiConsumer<Integer,Integer>)(a,b)->{
                adjList[a][b]=0;
                adjList[b][a]=0;

                boolean[] vis=new boolean[nodes+1];
                
                boolean flag=Helper.after_removal_is_connected(adjList,nodes,a,b,vis);
                // System.out.println(flag);

                if(!flag)
                {
                    int connected_components_a=Helper.connected_components(adjList,nodes,a);
                    int connected_components_b=Helper.connected_components(adjList,nodes,b);
                    // System.out.println(connected_components_a+" "+connected_components_b);

                    int[] new_parent=new int[nodes+1];
                    boolean[] temp=new boolean[nodes+1];
                    if(connected_components_a<connected_components_b)
                    {
                        int ultimate_parent_b=find_ultimate_parent(b);
                        union[ultimate_parent_b]=connected_components_b;

                        Helper.initialize_new_parent(adjList,new_parent,nodes,a,a,temp);
                        union[a]=connected_components_a;
                    }
                    else
                    {
                        int ultimate_parent_a=find_ultimate_parent(a);
                        union[ultimate_parent_a]=connected_components_a;

                        Helper.initialize_new_parent(adjList,new_parent,nodes,b,b,temp);
                        union[b]=connected_components_b;
                    
                    }
                    for(int i=1;i<=nodes;i++)
                        {
                            if(new_parent[i]!=0)
                            {
                                parent[i]=new_parent[i];
                            }
                        }

                    // for(int i=1;i<=nodes;i++)
                    //     {
                    //             System.out.print(parent[i]+" ");
                    //     }
                }
        });
    }

    @GetMapping("/initialization/{n}")
    private static String initialize(@PathVariable("n") int n,HttpServletRequest request)
    {
        Consumer<Integer> consumer=(Consumer<Integer>)map.get("init");
        consumer.accept(n);
        // System.out.println("initialization done!");
        return "Total size of graph : "+((parent.length)-1);
    }

    @GetMapping("/{query}/{a}/{b}")
    private static String execute_logics(@PathVariable("query") String query,@PathVariable("a") int a,@PathVariable("b") int b,HttpServletRequest request)
    {
        if(query.trim().equalsIgnoreCase("connect"))
        {
            BiConsumer<Integer,Integer> addItem=(BiConsumer<Integer,Integer>)map.get("connect");
            addItem.accept(a,b);
            return a+" and "+b+" connected successfully!";
        }
        else if(query.trim().equalsIgnoreCase("isconnected"))
        {
            BiFunction<Integer,Integer,Boolean> isConnected=(BiFunction<Integer,Integer,Boolean>)map.get("isConnected");
            Boolean ans=isConnected.apply(a,b);
            if(ans)
                return a+" and "+b+" is connected!";
            else
                return a+" and "+b+" is not connected!";
        }
        else if(query.trim().equalsIgnoreCase("Disconnect"))
        {
            BiConsumer<Integer,Integer> disconnect=(BiConsumer<Integer,Integer>)map.get("Disconnect");
            disconnect.accept(a,b);

            return a+" and "+b+" disconnected successfully!";

        }
         return "not correct argements and path!!";
    }

}
